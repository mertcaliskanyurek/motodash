package com.mertcaliskanyurek.motodash.domain.model

enum class ThemeMode(val displayName: String) {
    AUTO("Auto"),
    DAY("Day"),
    NIGHT("Night");

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}
