package com.polli.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.polli.android.theme.PolliColors
import com.polli.android.theme.PolliDimens
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/** Dimmed scrim behind modals / expanded search — ~37% black (half the old 75% barrier). */
val PolliModalBarrier: Color = Color(0x60000000)

/**
 * Shared frosted chrome for composer, modals, back buttons, overlays.
 * Tint should be [PolliColors.Foreground66] — keep its 66% alpha (do not bump to opaque).
 * Dark: `#333`@66%. Light: `#FFF`@66%.
 */
fun polliHazeStyle(tint: Color = PolliColors.Foreground66): HazeStyle {
    val isDark = PolliColors.isDark
    return HazeStyle(
        backgroundColor = tint,
        tints =
            if (isDark) {
                listOf(
                    HazeTint(Color.Black.copy(alpha = 0.22f)),
                    HazeTint(tint),
                )
            } else {
                listOf(
                    HazeTint(Color.White.copy(alpha = 0.18f)),
                    HazeTint(tint),
                )
            },
        blurRadius = 40.dp,
        noiseFactor = HazeDefaults.noiseFactor,
    )
}

/** Darker frost for the home search pill / expanded panel (solid [PolliColors.Foreground]). */
fun polliSearchPanelHazeStyle(tint: Color = PolliColors.Foreground): HazeStyle = HazeStyle(
    backgroundColor = tint.copy(alpha = if (PolliColors.isDark) 0.94f else 0.88f),
    tints = listOf(
        HazeTint(Color.Black.copy(alpha = if (PolliColors.isDark) 0.58f else 0.08f)),
        HazeTint(tint.copy(alpha = if (PolliColors.isDark) 0.82f else 0.9f)),
    ),
    blurRadius = 36.dp,
    noiseFactor = HazeDefaults.noiseFactor,
)

/** Same recipe as [polliHazeStyle] — modals match composer / back buttons. */
fun polliModalSheetHazeStyle(tint: Color = PolliColors.Foreground66): HazeStyle =
    polliHazeStyle(tint)

/** Same recipe as [polliHazeStyle] — bubble overlays match chrome. */
fun polliOverlayHazeStyle(tint: Color = PolliColors.Foreground66): HazeStyle =
    polliHazeStyle(tint)


@Composable
fun rememberPolliHazeState(): HazeState = remember { HazeState() }

/**
 * Full-screen tap target behind sheets / expanded search.
 *
 * Flat dim only — blur is applied on frosted chrome surfaces ([FrostedChromeSurface]),
 * never on the scrim. Matches zapstore: barrier is ~65% black, sheet gets backdrop blur.
 */
@Composable
fun PolliScreenScrim(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PolliModalBarrier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onDismiss,
            ),
    )
}

@OptIn(ExperimentalHazeApi::class)
@Composable
fun FrostedChromeSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    tint: Color = PolliColors.Foreground66,
    borderColor: Color = PolliColors.Border,
    hazeState: HazeState? = null,
    hazeStyle: HazeStyle? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = hazeStyle ?: polliHazeStyle(tint)
    val frostTint = style.backgroundColor
    // Always paint an opaque-enough underlay. hazeEffect alone is fully transparent until a
    // hazeSource has produced a frame — that made the composer / chrome look invisible.
    val chromeModifier = modifier
        .clip(shape)
        .graphicsLayer { clip = true }
        .background(frostTint)
        .border(PolliDimens.ShellBorderWidth, borderColor, shape)
        .then(
            if (hazeState != null) {
                Modifier.hazeEffect(state = hazeState, style = style) {
                    inputScale = HazeInputScale.Fixed(0.66f)
                    backgroundColor = frostTint
                }
            } else {
                Modifier
            },
        )
    Box(modifier = chromeModifier, content = content)
}

@Composable
fun FrostedCircleButton(
    onClick: () -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    tint: Color = PolliColors.Foreground66,
    borderColor: Color = PolliColors.Border,
    content: @Composable BoxScope.() -> Unit,
) {
    FrostedChromeSurface(
        modifier = modifier,
        shape = androidx.compose.foundation.shape.CircleShape,
        tint = tint,
        borderColor = borderColor,
        hazeState = hazeState,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
