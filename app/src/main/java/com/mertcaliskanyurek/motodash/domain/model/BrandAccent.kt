package com.mertcaliskanyurek.motodash.domain.model

enum class BrandAccent(
    val argb: Long,
    val displayName: String,
    val onAccentDarkText: Boolean = false
) {
    KTM_ORANGE(argb = 0xFFFF6600, displayName = "KTM Orange", onAccentDarkText = true),
    YAMAHA_BLUE(argb = 0xFF1E50FF, displayName = "Yamaha Blue", onAccentDarkText = false),
    KAWASAKI_GREEN(argb = 0xFF00E676, displayName = "Kawasaki Green", onAccentDarkText = true),
    DUCATI_RED(argb = 0xFFFF1744, displayName = "Ducati / Honda Red", onAccentDarkText = false),
    BMW_LIGHT_BLUE(argb = 0xFF00B0FF, displayName = "BMW Light Blue", onAccentDarkText = true),
    HI_VIS_YELLOW(argb = 0xFFFFD600, displayName = "High-Vis Yellow", onAccentDarkText = true);

    companion object {
        fun fromName(name: String?): BrandAccent =
            entries.firstOrNull { it.name == name } ?: KTM_ORANGE
    }
}
