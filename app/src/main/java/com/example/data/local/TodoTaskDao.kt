package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoTaskDao {
    @Query("SELECT * FROM todo_tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAllTasks(): Flow<List<TodoTaskEntity>>

    @Query("SELECT * FROM todo_tasks ORDER BY isCompleted ASC, createdAt DESC")
    suspend fun getAllTasksOnce(): List<TodoTaskEntity>

    @Query("SELECT * FROM todo_tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): TodoTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TodoTaskEntity): Long

    @Query("UPDATE todo_tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun setTaskCompleted(taskId: Long, isCompleted: Boolean)

    @Query("UPDATE todo_tasks SET title = :title, isCompleted = :isCompleted, tagId = :tagId WHERE id = :taskId")
    suspend fun updateTask(taskId: Long, title: String, isCompleted: Boolean, tagId: String)

    @Query("UPDATE todo_tasks SET tagId = :tagId WHERE id = :taskId")
    suspend fun updateTaskTag(taskId: Long, tagId: String)

    @Query("DELETE FROM todo_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("DELETE FROM todo_tasks WHERE isCompleted = 1")
    suspend fun clearCompletedTasks()
}
