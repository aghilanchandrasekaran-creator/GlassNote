package com.example

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GlassNoteDatabase
import com.example.data.local.WidgetPreferencesStore
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.model.WidgetCornerStyle
import com.example.ui.celebration.CelebrationOverlayActivity
import com.example.ui.components.CelebrationEvent
import com.example.ui.components.buildMotivationalWinCopy
import com.example.ui.quickadd.QuickAddActivity
import com.example.util.LauncherIconManager
import com.example.util.SoundEffectPlayer
import com.example.util.StrikeoutHaptics
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
    fun `task category tags persist, update inline, and resolve defaults safely`() = runTest {
        assertTrue(repository.addTask("Pay tuition", TaskTag.FINANCE))
        assertTrue(repository.addTask("Ship release", TaskTag.WORK))
        assertTrue(repository.addTask("General note"))

        val tasks = repository.getAllTasksOnce()
        assertEquals(3, tasks.size)
        assertEquals(TaskTag.FINANCE, tasks.first { it.title == "Pay tuition" }.tag)
        assertEquals(TaskTag.WORK, tasks.first { it.title == "Ship release" }.tag)
        assertEquals(TaskTag.NONE, tasks.first { it.title == "General note" }.tag)

        val workId = tasks.first { it.title == "Ship release" }.id
        repository.updateTaskTag(workId, TaskTag.URGENT)
        assertEquals(TaskTag.URGENT, repository.getTaskById(workId)?.tag)

        assertTrue(repository.updateTask(workId, "Ship release ASAP", false, TaskTag.PERSONAL))
        val updated = repository.getTaskById(workId)
        assertEquals("Ship release ASAP", updated?.title)
        assertEquals(TaskTag.PERSONAL, updated?.tag)
        assertEquals(TaskTag.NONE, TaskTag.fromId("unknown_tag_id"))
        assertEquals(5, syncCount)
    }

    @Test
    fun `database migration 1 to 2 preserves tasks with default none tag`() {
        val helperConfig = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `todo_tasks` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `title` TEXT NOT NULL,
                            `isCompleted` INTEGER NOT NULL,
                            `createdAt` INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(helperConfig)
        val db = helper.writableDatabase
        db.execSQL("INSERT INTO todo_tasks (id, title, isCompleted, createdAt) VALUES (1, 'Legacy note', 0, 1000)")
        GlassNoteDatabase.MIGRATION_1_2.migrate(db)

        db.query("SELECT title, tagId FROM todo_tasks WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Legacy note", cursor.getString(0))
            assertEquals(TaskTag.NONE.id, cursor.getString(1))
        }
        helper.close()
    }

    @Test
    fun `theme selection and widget minimize toggle persist and sync`() = runTest {
        repository.setTheme(GlassThemePreset.CRIMSON_EMBER)
        val prefsAfterTheme = repository.getPreferencesOnce()
        assertEquals(GlassThemePreset.CRIMSON_EMBER, prefsAfterTheme.themePreset)

        val firstMinimize = repository.toggleWidgetMinimized()
        assertTrue(firstMinimize)
        assertTrue(repository.getPreferencesOnce().isWidgetMinimized)

        val secondMinimize = repository.toggleWidgetMinimized()
        assertFalse(secondMinimize)
        assertFalse(repository.getPreferencesOnce().isWidgetMinimized)
        assertEquals(3, syncCount)
    }

    @Test
    fun `customize preferences persist transparency, edge sharpness, and strikeout styles`() = runTest {
        repository.setWidgetTransparency(80)
        repository.setMinimizedCornerStyle(WidgetCornerStyle.SHARP)
        repository.setExpandedCornerStyle(WidgetCornerStyle.SOFT)
        repository.setStrikeoutStyle(StrikeoutStyle.SQUIGGLY)

        val prefs = repository.getPreferencesOnce()
        assertEquals(80, prefs.widgetTransparency)
        assertEquals(WidgetCornerStyle.SHARP, prefs.minimizedCornerStyle)
        assertEquals(WidgetCornerStyle.SOFT, prefs.expandedCornerStyle)
        assertEquals(StrikeoutStyle.SQUIGGLY, prefs.strikeoutStyle)

        repository.setWidgetTransparency(100)
        repository.setStrikeoutStyle(StrikeoutStyle.ZIGZAG)
        val updated = repository.getPreferencesOnce()
        assertEquals(100, updated.widgetTransparency)
        assertEquals(StrikeoutStyle.ZIGZAG, updated.strikeoutStyle)
        assertEquals(6, syncCount)
    }

    @Test
    fun `launcher icon manager enables target alias and disables others`() {
        LauncherIconManager.applyThemeIcon(context, GlassThemePreset.SKY_FROST)
        val pm = context.packageManager
        val skyState = pm.getComponentEnabledSetting(
            ComponentName(context.packageName, GlassThemePreset.SKY_FROST.launcherAliasClassName)
        )
        val amberState = pm.getComponentEnabledSetting(
            ComponentName(context.packageName, GlassThemePreset.AMBER_STICKY.launcherAliasClassName)
        )
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, skyState)
        assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DISABLED, amberState)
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

    @Test
    fun `completion celebration toggle persists and completeTask stays idempotent`() = runTest {
        assertTrue(repository.getPreferencesOnce().completionCelebrationEnabled)

        repository.setCompletionCelebrationEnabled(false)
        assertFalse(repository.getPreferencesOnce().completionCelebrationEnabled)
        assertEquals(1, syncCount)

        repository.setCompletionCelebrationEnabled(true)
        assertTrue(repository.getPreferencesOnce().completionCelebrationEnabled)
        assertEquals(2, syncCount)

        assertTrue(repository.addTask("College fees payment", TaskTag.FINANCE))
        val taskId = repository.getAllTasksOnce().first().id
        val completed = repository.completeTask(taskId)
        assertTrue(completed?.isCompleted == true)
        assertTrue(repository.getTaskById(taskId)?.isCompleted == true)
        assertEquals(4, syncCount)

        // Calling completeTask on an already-completed task leaves it completed without redundant sync
        val alreadyDone = repository.completeTask(taskId)
        assertTrue(alreadyDone?.isCompleted == true)
        assertEquals(4, syncCount)
    }

    @Test
    fun `motivational win copy reflects remaining tasks and all-clear state and overlay launches`() {
        val partialWin = buildMotivationalWinCopy(
            CelebrationEvent(
                eventId = 101L,
                taskTitle = "College fees payment",
                tag = TaskTag.FINANCE,
                remainingActiveCount = 2,
            )
        )
        assertFalse(partialWin.allClear)
        assertTrue(partialWin.message.contains("College fees payment"))
        assertTrue(partialWin.message.contains("2"))

        val finalWin = buildMotivationalWinCopy(
            CelebrationEvent(
                eventId = 102L,
                taskTitle = "College fees payment",
                tag = TaskTag.FINANCE,
                remainingActiveCount = 0,
            )
        )
        assertTrue(finalWin.allClear)
        assertTrue(finalWin.message.contains("College fees payment"))

        val overlayIntent = Intent(context, CelebrationOverlayActivity::class.java).apply {
            putExtra(CelebrationOverlayActivity.EXTRA_TASK_ID, 42L)
        }
        ActivityScenario.launch<CelebrationOverlayActivity>(overlayIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun `strikeout vibration preference persists and haptics trigger safely`() = runTest {
        assertTrue(repository.getPreferencesOnce().strikeoutVibrationEnabled)

        repository.setStrikeoutVibrationEnabled(false)
        assertFalse(repository.getPreferencesOnce().strikeoutVibrationEnabled)

        repository.setStrikeoutVibrationEnabled(true)
        assertTrue(repository.getPreferencesOnce().strikeoutVibrationEnabled)

        StrikeoutHaptics.playStrikeoutFeel(context)
    }

    @Test
    fun `completion sound preference persists mute state and sound player runs safely`() = runTest {
        assertTrue(repository.getPreferencesOnce().completionSoundEnabled)

        repository.setCompletionSoundEnabled(false)
        assertFalse(repository.getPreferencesOnce().completionSoundEnabled)

        repository.setCompletionSoundEnabled(true)
        assertTrue(repository.getPreferencesOnce().completionSoundEnabled)

        SoundEffectPlayer.playCheckOffChime(context)
        SoundEffectPlayer.playUncheckTap(context)
    }

    @Test
    fun `light mode preference syncs widget and resolves light mode resources and colors`() = runTest {
        assertFalse(repository.getPreferencesOnce().isLightMode)

        repository.setLightMode(true)
        assertTrue(repository.getPreferencesOnce().isLightMode)
        assertEquals(1, syncCount)

        repository.setLightMode(false)
        assertFalse(repository.getPreferencesOnce().isLightMode)
        assertEquals(2, syncCount)

        assertNotEquals(
            GlassThemePreset.widgetFillRes(WidgetCornerStyle.ROUND, 20, isLightMode = false),
            GlassThemePreset.widgetFillRes(WidgetCornerStyle.ROUND, 20, isLightMode = true),
        )
        assertNotEquals(
            GlassThemePreset.widgetItemRes(WidgetCornerStyle.CRISP, isLightMode = false),
            GlassThemePreset.widgetItemRes(WidgetCornerStyle.CRISP, isLightMode = true),
        )
        assertNotEquals(
            GlassThemePreset.widgetAddBarRes(WidgetCornerStyle.SOFT, isLightMode = false),
            GlassThemePreset.widgetAddBarRes(WidgetCornerStyle.SOFT, isLightMode = true),
        )
        assertNotEquals(
            GlassThemePreset.widgetIconPillRes(isLightMode = false),
            GlassThemePreset.widgetIconPillRes(isLightMode = true),
        )
        assertNotEquals(
            GlassThemePreset.AMBER_STICKY.accentColor(isLightMode = false),
            GlassThemePreset.AMBER_STICKY.accentColor(isLightMode = true),
        )
        assertNotEquals(
            TaskTag.WORK.displayColor(isLightMode = false),
            TaskTag.WORK.displayColor(isLightMode = true),
        )
    }

    @Test
    fun `main activity launches cleanly and continuous transparency values clamp and persist`() = runTest {
        repository.setWidgetTransparency(43)
        assertEquals(43, repository.getPreferencesOnce().widgetTransparency)

        repository.setWidgetTransparency(150)
        assertEquals(100, repository.getPreferencesOnce().widgetTransparency)

        repository.setWidgetTransparency(-12)
        assertEquals(0, repository.getPreferencesOnce().widgetTransparency)

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }
}
