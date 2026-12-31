package com.mertcaliskanyurek.motodash.domain.model

enum class SpeedUnit(val label: String, val altitudeLabel: String) {
    KMH(label = "KM/H", altitudeLabel = "m"),
    MPH(label = "MPH", altitudeLabel = "ft");

    companion object {
        fun fromName(name: String?): SpeedUnit =
            entries.firstOrNull { it.name == name } ?: KMH
    }
}
