package com.polli.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb

/**
 * Resolved Polli neutrals for the current light/dark appearance + accent.
 *
 * Opacity ladder for text / frost: **100%** (plain), **66%**, **33%**, then 16 / 11 / 8 / 4.
 * There is no 85% step.
 */
data class PolliColorScheme(
    val isDark: Boolean,
    /** App canvas — accent-tinted. */
    val background: Color,
    /** Solid elevated chrome (#232323 dark / #FFFFFF light). */
    val foreground: Color,
    /**
     * Frost / see-through chrome tint.
     * Dark: `#333333` @ 66% (reads ~`#232323` over the canvas, with blur).
     * Light: `#FFFFFF` @ 66%.
     */
    val foreground66: Color,
    val foreground33: Color,
    /** Primary text / icons — plain white (dark) or plain black (light). */
    val text: Color,
    val text66: Color,
    val text33: Color,
    val text16: Color,
    val text11: Color,
    val text8: Color,
    val text4: Color,
    val border: Color,
    val divider: Color,
    /** True-black overlays (scrims, quote washes) — mode-independent. */
    val overlay66: Color,
    val overlay33: Color,
    val overlay16: Color,
    val overlay8: Color,
    /** Always `#FFFFFF` — on-accent labels, outgoing bubble body, etc. */
    val absoluteWhite: Color,
) {
    fun backgroundArgb(): Int = background.toArgb()
}

object PolliColorSchemes {
    private val AbsoluteWhite = Color(0xFFFFFFFF)
    private val AbsoluteBlack = Color(0xFF000000)

    /** Dark canvas base — darker than legacy #121212. */
    private val DarkCanvasBase = Color(0xFF0A0A0A)

    /** Solid dark chrome — matches the visual weight of #333@66% frost. */
    private val DarkForegroundSolid = Color(0xFF232323)

    /** Frost base — #333 at 66% opacity. */
    private val DarkForeground66 = Color(0xA8333333)

    private val DarkForeground33 = Color(0x54333333)

    /** Light canvas — slightly deeper than pure paper gray. */
    private val LightCanvasBase = Color(0xFFE6E6E9)

    fun create(isDark: Boolean, accent: Color): PolliColorScheme =
        if (isDark) dark(accent) else light(accent)

    fun dark(accent: Color): PolliColorScheme {
        val background = lerp(DarkCanvasBase, accent, 0.05f)
        return PolliColorScheme(
            isDark = true,
            background = background,
            foreground = DarkForegroundSolid,
            foreground66 = DarkForeground66,
            foreground33 = DarkForeground33,
            text = AbsoluteWhite,
            text66 = AbsoluteWhite.copy(alpha = 0.66f),
            text33 = AbsoluteWhite.copy(alpha = 0.33f),
            text16 = AbsoluteWhite.copy(alpha = 0.16f),
            text11 = AbsoluteWhite.copy(alpha = 0.11f),
            text8 = AbsoluteWhite.copy(alpha = 0.08f),
            text4 = AbsoluteWhite.copy(alpha = 0.04f),
            border = AbsoluteWhite.copy(alpha = 0.11f),
            divider = AbsoluteWhite.copy(alpha = 0.08f),
            overlay66 = AbsoluteBlack.copy(alpha = 0.66f),
            overlay33 = AbsoluteBlack.copy(alpha = 0.33f),
            overlay16 = AbsoluteBlack.copy(alpha = 0.16f),
            overlay8 = AbsoluteBlack.copy(alpha = 0.08f),
            absoluteWhite = AbsoluteWhite,
        )
    }

    fun light(accent: Color): PolliColorScheme {
        val background = lerp(LightCanvasBase, accent, 0.035f)
        return PolliColorScheme(
            isDark = false,
            background = background,
            foreground = AbsoluteWhite,
            foreground66 = AbsoluteWhite.copy(alpha = 0.66f),
            foreground33 = AbsoluteWhite.copy(alpha = 0.33f),
            text = AbsoluteBlack,
            text66 = AbsoluteBlack.copy(alpha = 0.66f),
            text33 = AbsoluteBlack.copy(alpha = 0.33f),
            text16 = AbsoluteBlack.copy(alpha = 0.16f),
            text11 = AbsoluteBlack.copy(alpha = 0.11f),
            text8 = AbsoluteBlack.copy(alpha = 0.08f),
            text4 = AbsoluteBlack.copy(alpha = 0.04f),
            border = AbsoluteBlack.copy(alpha = 0.11f),
            divider = AbsoluteBlack.copy(alpha = 0.08f),
            overlay66 = AbsoluteBlack.copy(alpha = 0.66f),
            overlay33 = AbsoluteBlack.copy(alpha = 0.33f),
            overlay16 = AbsoluteBlack.copy(alpha = 0.16f),
            overlay8 = AbsoluteBlack.copy(alpha = 0.08f),
            absoluteWhite = AbsoluteWhite,
        )
    }
}

val LocalPolliColorScheme = staticCompositionLocalOf {
    PolliColorSchemes.dark(AccentThemes.palette(com.polli.domain.prefs.AccentPreset.Default).solid)
}

/** Current scheme from [PolliTheme]. Prefer this in Compose over static snapshots. */
val polliColors: PolliColorScheme
    @Composable
    @ReadOnlyComposable
    get() = LocalPolliColorScheme.current

/**
 * Semantic Polli neutrals — resolve from the active [PolliColorScheme].
 *
 * [PolliTheme] installs the scheme synchronously so these getters stay in sync during
 * composition. Still prefer [polliColors] / [LocalPolliColorScheme] in Compose, and
 * never cache [PolliColors] values in `private val` / `remember { }` without a theme key.
 */
object PolliColors {
    @Volatile
    private var installed: PolliColorScheme =
        PolliColorSchemes.dark(AccentThemes.palette(com.polli.domain.prefs.AccentPreset.Default).solid)

    fun install(scheme: PolliColorScheme) {
        installed = scheme
    }

    val current: PolliColorScheme get() = installed

    val isDark: Boolean get() = installed.isDark

    val Background: Color get() = installed.background
    val Foreground: Color get() = installed.foreground
    val Foreground66: Color get() = installed.foreground66
    val Foreground33: Color get() = installed.foreground33

    val Text: Color get() = installed.text
    val Text66: Color get() = installed.text66
    val Text33: Color get() = installed.text33
    val Text16: Color get() = installed.text16
    val Text11: Color get() = installed.text11
    val Text8: Color get() = installed.text8
    val Text4: Color get() = installed.text4

    val Border: Color get() = installed.border
    val Divider: Color get() = installed.divider

    val Overlay66: Color get() = installed.overlay66
    val Overlay33: Color get() = installed.overlay33
    val Overlay16: Color get() = installed.overlay16
    val Overlay8: Color get() = installed.overlay8

    /** Always `#FFFFFF` — on-accent / outgoing bubble body. */
    val White: Color get() = installed.absoluteWhite

    /** Zapstore rouge — destructive actions (theme-independent). */
    val Rouge = Color(0xFFFF4778)
    val RougeEnd = Color(0xFFFF005E)
    val Rouge66 = Color(0xA8FF4778)
    val Destructive = Rouge
}
