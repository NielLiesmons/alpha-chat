package com.polli.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.polli.domain.prefs.UiPreferences

val LocalUiPreferences = staticCompositionLocalOf<UiPreferences> {
    error("UiPreferences not provided")
}

@Composable
fun PolliTheme(
    prefs: UiPreferences,
    uiScaleRevision: Int = 0,
    content: @Composable () -> Unit,
) {
    val accentPalette = rememberAccentPalette(prefs, prefsRevision = uiScaleRevision)
    val scaledDensity = rememberScaledDensity(prefs, uiScaleRevision)
    val systemDark = isSystemInDarkTheme()
    val themeMode = prefs.themeMode
    val isDark = themeMode.resolveIsDark(systemDark)
    // Install synchronously inside remember so PolliColors.* is correct for this frame
    // (SideEffect was one frame late and froze remembered / file-level snapshots).
    val scheme = remember(isDark, accentPalette.solid, uiScaleRevision, themeMode) {
        PolliColorSchemes.create(isDark, accentPalette.solid).also { PolliColors.install(it) }
    }
    // Re-assert on every composition in case another Activity overwrote the process singleton.
    PolliColors.install(scheme)
    val colorScheme =
        if (scheme.isDark) {
            darkColorScheme(
                primary = accentPalette.solid,
                onPrimary = scheme.absoluteWhite,
                secondary = accentPalette.light,
                background = scheme.background,
                surface = scheme.background,
                surfaceVariant = scheme.foreground,
                onBackground = scheme.text,
                onSurface = scheme.text,
                outline = scheme.border,
            )
        } else {
            lightColorScheme(
                primary = accentPalette.solid,
                onPrimary = scheme.absoluteWhite,
                secondary = accentPalette.light,
                background = scheme.background,
                surface = scheme.foreground,
                surfaceVariant = scheme.foreground,
                onBackground = scheme.text,
                onSurface = scheme.text,
                outline = scheme.border,
            )
        }
    CompositionLocalProvider(
        LocalUiPreferences provides prefs,
        LocalAccentPalette provides accentPalette,
        LocalPolliColorScheme provides scheme,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PolliTypography,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.background),
            ) {
                content()
            }
        }
    }
}
