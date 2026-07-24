package com.polli.core

/** UI scale presets — mirrors [com.polli.domain.prefs.UiScalePreset]. */
enum class UiScalePreset(val factor: Float, val label: String) {
    Small(0.85f, "Small"),
    Step2(0.90f, ""),
    Step3(0.95f, ""),
    Normal(1.00f, "Normal"),
    Step5(1.04f, ""),
    Step6(1.08f, ""),
    Large(1.12f, "Large"),
}

object UiScale {
    const val MIN_EFFECTIVE = 0.8f
    const val MAX_EFFECTIVE = 1.35f

    fun effective(preset: UiScalePreset, systemScale: Float = 1f, respectSystem: Boolean = false): Float {
        return preset.factor.coerceIn(MIN_EFFECTIVE, MAX_EFFECTIVE)
    }
}
