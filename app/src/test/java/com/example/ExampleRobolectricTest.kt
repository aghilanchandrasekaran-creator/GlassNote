package com.example

import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GlassNoteDatabase
import com.example.data.local.WidgetPreferencesStore
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.ui.quickadd.QuickAddActivity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: GlassNoteDatabase
    private lateinit var repository: TaskRepository
    private var syncCount = 0

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, GlassNoteDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        syncCount = 0
        repository = TaskRepository(
            appContext = context,
            taskDao = database.todoTaskDao(),
            preferencesStore = WidgetPreferencesStore(context),
            onWidgetSyncRequested = { syncCount++ },
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name matches GlassNote`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("GlassNote", appName)
    }

    @Test
    fun `adding, editing, toggling, and clearing tasks syncs widget`() = runTest {
        assertFalse(repository.addTask("   "))
        assertTrue(repository.addTask("Buy espresso beans"))
        assertTrue(repository.addTask("Review design spec"))

        val tasks = repository.getAllTasksOnce()
        assertEquals(2, tasks.size)
        assertEquals(2, syncCount)

        val targetId = tasks.first().id
        assertTrue(repository.updateTask(targetId, "Buy dark roast beans", true))
        val afterEdit = repository.getTaskById(targetId)
        assertEquals("Buy dark roast beans", afterEdit?.title)
        assertTrue(afterEdit?.isCompleted == true)

        repository.toggleTask(targetId)
        assertFalse(repository.getTaskById(targetId)?.isCompleted == true)

        repository.toggleTask(targetId)
        repository.clearCompletedTasks()
        val afterClear = repository.getAllTasksOnce()
        assertEquals(1, afterClear.size)
        assertEquals(6, syncCount)
    }

    @Test
    fun `theme selection and widget minimize toggle persist and sync`() = runTest {
        repository.setTheme(GlassThemePreset.SAGE_MINT)
        val prefsAfterTheme = repository.getPreferencesOnce()
        assertEquals(GlassThemePreset.SAGE_MINT, prefsAfterTheme.themePreset)

        val firstMinimize = repository.toggleWidgetMinimized()
        assertTrue(firstMinimize)
        assertTrue(repository.getPreferencesOnce().isWidgetMinimized)

        val secondMinimize = repository.toggleWidgetMinimized()
        assertFalse(secondMinimize)
        assertFalse(repository.getPreferencesOnce().isWidgetMinimized)
        assertEquals(3, syncCount)
    }

    @Test
    fun `quick add activity launches cleanly in add and edit modes`() {
        ActivityScenario.launch(QuickAddActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }

        val editIntent = Intent(context, QuickAddActivity::class.java).apply {
            putExtra(QuickAddActivity.EXTRA_TASK_ID, 42L)
        }
        ActivityScenario.launch<QuickAddActivity>(editIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }
}
