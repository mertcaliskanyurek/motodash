package com.mertcaliskanyurek.motodash.domain.model

enum class QuickActionType(val defaultLabel: String) {
    NAVIGATION("Nav"),
    PHONE("Phone"),
    APP_DRAWER("Apps"),
    SETTINGS("Settings"),
    CUSTOM_APP("App");

    companion object {
        fun fromName(name: String?, fallback: QuickActionType): QuickActionType =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}

data class QuickActionSlot(
    val index: Int,
    val type: QuickActionType,
    val packageName: String? = null,
    val customLabel: String? = null
) {
    val label: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: type.defaultLabel

    companion object {
        const val SLOT_COUNT = 4

        fun defaultSlots(): List<QuickActionSlot> = listOf(
            QuickActionSlot(index = 0, type = QuickActionType.NAVIGATION),
            QuickActionSlot(index = 1, type = QuickActionType.PHONE),
            QuickActionSlot(index = 2, type = QuickActionType.APP_DRAWER),
            QuickActionSlot(index = 3, type = QuickActionType.SETTINGS)
        )
    }
}
