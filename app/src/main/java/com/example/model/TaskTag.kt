package com.example.model

import androidx.compose.ui.graphics.Color

enum class TaskTag(
    val id: String,
    val displayName: String,
    val color: Color,
    val lightColor: Color,
) {
    NONE(
        id = "none",
        displayName = "General",
        color = Color(0xFF94A3B8),
        lightColor = Color(0xFF64748B),
    ),
    WORK(
        id = "work",
        displayName = "Work",
        color = Color(0xFF38BDF8),
        lightColor = Color(0xFF0284C7),
    ),
    PERSONAL(
        id = "personal",
        displayName = "Personal",
        color = Color(0xFF34D399),
        lightColor = Color(0xFF059669),
    ),
    URGENT(
        id = "urgent",
        displayName = "Urgent",
        color = Color(0xFFFB7185),
        lightColor = Color(0xFFE11D48),
    ),
    FINANCE(
        id = "finance",
        displayName = "Finance",
        color = Color(0xFFFACC15),
        lightColor = Color(0xFFD97706),
    ),
    STUDY(
        id = "study",
        displayName = "Study",
        color = Color(0xFFA78BFA),
        lightColor = Color(0xFF7C3AED),
    ),
    IDEAS(
        id = "ideas",
        displayName = "Ideas",
        color = Color(0xFFFB923C),
        lightColor = Color(0xFFEA580C),
    );

    fun displayColor(isLightMode: Boolean): Color = if (isLightMode) lightColor else color

    companion object {
        fun fromId(id: String?): TaskTag =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}
