package com.polli.android.theme

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import androidx.core.view.WindowCompat
import com.polli.android.settings.AppPrefs
import com.polli.ui.theme.AccentThemes
import com.polli.ui.theme.PolliColorSchemes
import com.polli.ui.theme.PolliColors

/** Sync window status/nav/decor colors with the active Polli light/dark scheme. */
object PolliWindowChrome {
    fun apply(activity: Activity, prefs: AppPrefs = AppPrefs(activity)) {
        val accent = AccentThemes.palette(prefs.accentPreset).solid
        val systemDark =
            (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        val isDark = prefs.themeMode.resolveIsDark(systemDark)
        val scheme = PolliColorSchemes.create(isDark, accent)
        PolliColors.install(scheme)
        val bg = scheme.backgroundArgb()
        activity.window.statusBarColor = bg
        activity.window.navigationBarColor = bg
        activity.window.decorView.setBackgroundColor(bg)
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = !scheme.isDark
            isAppearanceLightNavigationBars = !scheme.isDark
        }
    }

    /** Fallback before prefs are available — dark untinted canvas. */
    fun applyDarkFallback(activity: Activity) {
        val bg = AndroidColor.parseColor("#0A0A0A")
        activity.window.statusBarColor = bg
        activity.window.navigationBarColor = bg
        activity.window.decorView.setBackgroundColor(bg)
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
    }
}
