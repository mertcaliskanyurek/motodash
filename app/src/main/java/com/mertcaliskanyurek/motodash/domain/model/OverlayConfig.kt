package com.mertcaliskanyurek.motodash.domain.model

enum class OverlayPosition(val displayName: String) {
    TOP("Top"),
    BOTTOM("Bottom"),
    LEFT_EDGE("Left"),
    RIGHT_EDGE("Right");

    val isVertical: Boolean
        get() = this == LEFT_EDGE || this == RIGHT_EDGE

    companion object {
        fun fromName(name: String?): OverlayPosition =
            entries.firstOrNull { it.name == name } ?: TOP
    }
}

enum class OverlaySize(val displayName: String, val buttonSizeDp: Int) {
    SMALL("Small", 48),
    MEDIUM("Medium", 58),
    LARGE("Large", 68);

    companion object {
        fun fromName(name: String?): OverlaySize =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

data class OverlayConfig(
    val enabled: Boolean = true,
    val position: OverlayPosition = OverlayPosition.TOP,
    val size: OverlaySize = OverlaySize.MEDIUM,
    val opacity: Float = DEFAULT_OPACITY
) {
    companion object {
        const val MIN_OPACITY = 0.4f
        const val MAX_OPACITY = 1.0f
        const val DEFAULT_OPACITY = 0.9f
    }
}
