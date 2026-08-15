package com.polli.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.polli.android.icons.PolliIcon
import com.polli.android.icons.PolliIconName
import com.polli.android.theme.PolliColors
import com.polli.android.theme.PolliDimens
import dev.chrisbanes.haze.HazeState

/**
 * Standard circular back control — matches the chat header exactly
 * (36dp circle, 20dp chevron, 3dp optical end pad, White33).
 *
 * Pass [hazeState] only when the button sits over scrollable content that
 * should blur through; most settings/detail screens omit it.
 * Chrome uses [PolliColors.Foreground66] (dark `#333`@66% / light `#FFF`@66%).
 */
@Composable
fun RoundBackButton(
    onClick: () -> Unit,
    hazeState: HazeState? = null,
    iconSize: Dp = PolliDimens.DetailBackIconSize,
    iconEndPadding: Dp = PolliDimens.DetailBackIconEndPadding,
) {
    val buttonSize = PolliDimens.DetailBackButtonSize
    val iconModifier = if (iconEndPadding > 0.dp) {
        Modifier.padding(end = iconEndPadding)
    } else {
        Modifier
    }
    if (hazeState != null) {
        FrostedCircleButton(
            onClick = onClick,
            hazeState = hazeState,
            modifier = Modifier.size(buttonSize),
        ) {
            PolliIcon(
                PolliIconName.ChevronLeft,
                iconSize,
                PolliColors.Text33,
                modifier = iconModifier,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(buttonSize)
                .clip(CircleShape)
                .background(PolliColors.Foreground66)
                .border(PolliDimens.ShellBorderWidth, PolliColors.Border, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            PolliIcon(
                PolliIconName.ChevronLeft,
                iconSize,
                PolliColors.Text33,
                modifier = iconModifier,
            )
        }
    }
}
