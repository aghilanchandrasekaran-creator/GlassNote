package com.example.model

enum class CalendarMarkStyle(
    val id: String,
    val displayName: String,
) {
    GREEN_FILL(
        id = "green_fill",
        displayName = "Green",
    ),
    CROSSED_OUT(
        id = "crossed_out",
        displayName = "Crossed",
    ),
    BOTH(
        id = "both",
        displayName = "Both",
    );

    companion object {
        fun fromId(id: String?): CalendarMarkStyle =
            entries.firstOrNull { it.id == id } ?: GREEN_FILL
    }
}
