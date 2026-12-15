package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.TaskTag

@Entity(tableName = "todo_tasks")
data class TodoTaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val tagId: String = TaskTag.NONE.id,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val tag: TaskTag
        get() = TaskTag.fromId(tagId)
}
