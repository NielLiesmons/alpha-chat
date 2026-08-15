package com.polli.domain.prefs

/** App appearance — System follows the OS; otherwise forced Light or Dark. */
enum class ThemeMode(val id: String, val label: String) {
    System("system", "System"),
    Dark("dark", "Dark"),
    Light("light", "Light"),
    ;

    fun resolveIsDark(systemDark: Boolean): Boolean =
        when (this) {
            System -> systemDark
            Dark -> true
            Light -> false
        }

    companion object {
        fun fromId(id: String): ThemeMode =
            entries.find { it.id == id } ?: System
    }
}
