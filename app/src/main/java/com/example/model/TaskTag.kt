package com.example.model

import androidx.compose.ui.graphics.Color

enum class TaskTag(
    val id: String,
    val displayName: String,
    val color: Color,
) {
    NONE(
        id = "none",
        displayName = "General",
        color = Color(0xFF94A3B8),
    ),
    WORK(
        id = "work",
        displayName = "Work",
        color = Color(0xFF38BDF8),
    ),
    PERSONAL(
        id = "personal",
        displayName = "Personal",
        color = Color(0xFF34D399),
    ),
    URGENT(
        id = "urgent",
        displayName = "Urgent",
        color = Color(0xFFFB7185),
    ),
    FINANCE(
        id = "finance",
        displayName = "Finance",
        color = Color(0xFFFACC15),
    ),
    STUDY(
        id = "study",
        displayName = "Study",
        color = Color(0xFFA78BFA),
    ),
    IDEAS(
        id = "ideas",
        displayName = "Ideas",
        color = Color(0xFFFB923C),
    );

    companion object {
        fun fromId(id: String?): TaskTag =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}
