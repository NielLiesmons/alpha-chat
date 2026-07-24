package com.polli.domain.prefs

/**
 * Seven-step UI scale — Small … Normal … Large.
 * Default is the second-from-right step (slightly above 1.0).
 */
enum class UiScalePreset(val factor: Float, val label: String) {
    Small(0.85f, "Small"),
    Step2(0.90f, ""),
    Step3(0.95f, ""),
    Normal(1.00f, "Normal"),
    Step5(1.04f, ""),
    Step6(1.08f, ""),
    Large(1.12f, "Large"),
    ;

    val anchor: UiScaleAnchor
        get() = when (ordinal) {
            in 0..1 -> UiScaleAnchor.Small
            in 2..4 -> UiScaleAnchor.Normal
            else -> UiScaleAnchor.Large
        }

    /** User-facing label — intermediate steps inherit their anchor name. */
    val displayLabel: String
        get() = label.ifBlank {
            when (anchor) {
                UiScaleAnchor.Small -> "Small"
                UiScaleAnchor.Normal -> "Normal"
                UiScaleAnchor.Large -> "Large"
            }
        }

    companion object {
        /** Second-most-right step — the resting / default scale. */
        val default: UiScalePreset = Step6
    }
}

enum class UiScaleAnchor { Small, Normal, Large }
