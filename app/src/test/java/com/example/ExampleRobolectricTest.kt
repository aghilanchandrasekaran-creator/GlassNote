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
import com.example.data.repository.HabitRepository
import com.example.data.repository.TaskRepository
import com.example.model.CalendarMarkStyle
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.model.WidgetCornerStyle
import com.example.ui.celebration.CelebrationOverlayActivity
import com.example.ui.components.CelebrationEvent
import com.example.ui.components.buildMotivationalWinCopy
import com.example.ui.quickadd.QuickAddActivity
import com.example.util.HabitDateUtils
import com.example.util.LauncherIconManager
import com.example.util.SoundEffectPlayer
import com.example.util.StrikeoutHaptics
import com.example.widget.GlassNoteHabitWidgetReceiver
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
    fun `app name matches GlassSpace`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("GlassSpace", appName)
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

    @Test
    fun `database migration 2 to 3 preserves tasks and creates habit tables`() {
        val helperConfig = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `todo_tasks` (
                            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            `title` TEXT NOT NULL,
                            `isCompleted` INTEGER NOT NULL,
                            `createdAt` INTEGER NOT NULL,
                            `tagId` TEXT NOT NULL DEFAULT 'none'
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val helper = FrameworkSQLiteOpenHelperFactory().create(helperConfig)
        val db = helper.writableDatabase
        db.execSQL("INSERT INTO todo_tasks (id, title, isCompleted, createdAt, tagId) VALUES (1, 'Keep me', 0, 1000, 'work')")
        GlassNoteDatabase.MIGRATION_2_3.migrate(db)

        db.query("SELECT title, tagId FROM todo_tasks WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Keep me", cursor.getString(0))
            assertEquals("work", cursor.getString(1))
        }
        db.execSQL("INSERT INTO habits (id, title, createdAt) VALUES (10, 'Drink water', 2000)")
        db.execSQL("INSERT INTO habit_logs (habitId, dateKey, completedAt) VALUES (10, 20261219, 3000)")
        db.query("SELECT COUNT(*) FROM habit_logs WHERE habitId = 10").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1, cursor.getInt(0))
        }
        helper.close()
    }

    @Test
    fun `habit repository supports CRUD, daily toggling, calendar mark styles, and cascade delete`() = runTest {
        var habitSyncs = 0
        val habitRepository = HabitRepository(
            appContext = context,
            habitDao = database.habitDao(),
            preferencesStore = WidgetPreferencesStore(context),
            onHabitWidgetSyncRequested = { habitSyncs++ },
        )

        assertFalse(habitRepository.addHabit("   "))
        assertTrue(habitRepository.addHabit("Read 20 pages"))
        val habit = habitRepository.getAllHabitsOnce().first()
        assertEquals("Read 20 pages", habit.title)
        assertEquals(1, habitSyncs)

        val today = HabitDateUtils.todayDateKey()
        assertTrue(habitRepository.toggleHabitForDate(habit.id, today))
        assertTrue(habitRepository.isHabitCompletedForDate(habit.id, today))
        assertEquals(2, habitSyncs)

        assertFalse(habitRepository.toggleHabitForDate(habit.id, today))
        assertFalse(habitRepository.isHabitCompletedForDate(habit.id, today))
        assertEquals(3, habitSyncs)

        assertTrue(habitRepository.updateHabitTitle(habit.id, "Read 30 pages"))
        assertEquals("Read 30 pages", habitRepository.getHabitById(habit.id)?.title)
        assertEquals(4, habitSyncs)

        assertEquals(CalendarMarkStyle.GREEN_FILL, habitRepository.getPreferencesOnce().calendarMarkStyle)
        habitRepository.setCalendarMarkStyle(CalendarMarkStyle.CROSSED_OUT)
        assertEquals(CalendarMarkStyle.CROSSED_OUT, habitRepository.getPreferencesOnce().calendarMarkStyle)
        habitRepository.setCalendarMarkStyle(CalendarMarkStyle.BOTH)
        assertEquals(CalendarMarkStyle.BOTH, habitRepository.getPreferencesOnce().calendarMarkStyle)
        assertEquals(CalendarMarkStyle.GREEN_FILL, CalendarMarkStyle.fromId("unknown_style"))

        assertTrue(habitRepository.toggleHabitWidgetMinimized())
        assertTrue(habitRepository.getPreferencesOnce().isHabitWidgetMinimized)

        habitRepository.toggleHabitForDate(habit.id, today)
        habitRepository.deleteHabit(habit.id)
        assertTrue(habitRepository.getAllHabitsOnce().isEmpty())
        assertTrue(habitRepository.getAllLogsOnce().isEmpty())
    }

    @Test
    fun `habit date utilities compute streaks, monthly totals, and month shifts accurately`() {
        val today = 20261219
        val completed = setOf(
            20261219,
            20261218,
            20261217,
            20261210,
            20261130,
        )
        assertEquals(3, HabitDateUtils.currentStreak(completed, today))
        assertEquals(4, HabitDateUtils.monthlyCompletionCount(completed, 2026, 12))
        assertEquals(1, HabitDateUtils.monthlyCompletionCount(completed, 2026, 11))
        assertEquals(2027 to 1, HabitDateUtils.shiftMonth(2026, 12, 1))
        assertEquals(2025 to 12, HabitDateUtils.shiftMonth(2026, 1, -1))
        assertEquals(2026, HabitDateUtils.yearOf(today))
        assertEquals(12, HabitDateUtils.monthOf(today))
        assertEquals(19, HabitDateUtils.dayOf(today))

        // Streak remains active if yesterday is completed even before today is checked off
        val yesterdayOnly = setOf(20261218, 20261217)
        assertEquals(2, HabitDateUtils.currentStreak(yesterdayOnly, today))
    }

    @Test
    fun `habit widget receiver is registered and habit activities launch cleanly`() {
        val receiverInfo = context.packageManager.getReceiverInfo(
            ComponentName(context, GlassNoteHabitWidgetReceiver::class.java),
            PackageManager.GET_META_DATA,
        )
        val tasksReceiverInfo = context.packageManager.getReceiverInfo(
            ComponentName(context, com.example.widget.GlassNoteWidgetReceiver::class.java),
            PackageManager.GET_META_DATA,
        )
        assertTrue(tasksReceiverInfo.exported)
        assertTrue(tasksReceiverInfo.metaData?.containsKey("android.appwidget.provider") == true)

        assertTrue(receiverInfo.exported)
        assertTrue(receiverInfo.metaData?.containsKey("android.appwidget.provider") == true)

        val quickAddHabitIntent = Intent(context, QuickAddActivity::class.java).apply {
            putExtra(QuickAddActivity.EXTRA_IS_HABIT, true)
        }
        ActivityScenario.launch<QuickAddActivity>(quickAddHabitIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }

        val habitsTabIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_START_TAB, MainActivity.TAB_HABITS)
            putExtra(MainActivity.EXTRA_SELECT_HABIT_ID, 7L)
        }
        ActivityScenario.launch<MainActivity>(habitsTabIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun `habit cheer message, idempotent completeHabitForToday, and habit celebration overlay work`() = runTest {
        var habitSyncs = 0
        val habitRepository = HabitRepository(
            appContext = context,
            habitDao = database.habitDao(),
            preferencesStore = WidgetPreferencesStore(context),
            onHabitWidgetSyncRequested = { habitSyncs++ },
        )
        assertTrue(habitRepository.addHabit("Morning run"))
        val habitId = habitRepository.getAllHabitsOnce().first().id

        val first = habitRepository.completeHabitForToday(habitId)
        assertTrue(first?.second == true)
        assertEquals(2, habitSyncs)

        val second = habitRepository.completeHabitForToday(habitId)
        assertFalse(second?.second == true)
        assertEquals(2, habitSyncs)

        val partialCheer = buildMotivationalWinCopy(
            CelebrationEvent(
                eventId = 201L,
                taskTitle = "Morning run",
                tag = TaskTag.NONE,
                remainingActiveCount = 1,
                isHabit = true,
                streakDays = 5,
            )
        )
        assertFalse(partialCheer.allClear)
        assertTrue(partialCheer.message.contains("Morning run"))

        val allDoneCheer = buildMotivationalWinCopy(
            CelebrationEvent(
                eventId = 202L,
                taskTitle = "Morning run",
                tag = TaskTag.NONE,
                remainingActiveCount = 0,
                isHabit = true,
                streakDays = 5,
            )
        )
        assertTrue(allDoneCheer.allClear)
        assertTrue(allDoneCheer.message.contains("5-day streak"))

        val habitOverlayIntent = Intent(context, CelebrationOverlayActivity::class.java).apply {
            putExtra(CelebrationOverlayActivity.EXTRA_IS_HABIT, true)
            putExtra(CelebrationOverlayActivity.EXTRA_HABIT_ID, 12L)
        }
        ActivityScenario.launch<CelebrationOverlayActivity>(habitOverlayIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun `habit celebration toggle is independent from task celebration and habit customize syncs`() = runTest {
        var habitSyncs = 0
        val habitRepository = HabitRepository(
            appContext = context,
            habitDao = database.habitDao(),
            preferencesStore = WidgetPreferencesStore(context),
            onHabitWidgetSyncRequested = { habitSyncs++ },
        )

        assertTrue(repository.getPreferencesOnce().completionCelebrationEnabled)
        assertTrue(habitRepository.getPreferencesOnce().habitCelebrationEnabled)

        repository.setCompletionCelebrationEnabled(false)
        assertFalse(repository.getPreferencesOnce().completionCelebrationEnabled)
        assertTrue(habitRepository.getPreferencesOnce().habitCelebrationEnabled)

        habitRepository.setHabitCelebrationEnabled(false)
        assertFalse(habitRepository.getPreferencesOnce().habitCelebrationEnabled)
        assertEquals(1, habitSyncs)

        repository.setCompletionCelebrationEnabled(true)
        assertTrue(repository.getPreferencesOnce().completionCelebrationEnabled)
        assertFalse(habitRepository.getPreferencesOnce().habitCelebrationEnabled)

        habitRepository.setWidgetTransparency(135)
        assertEquals(100, habitRepository.getPreferencesOnce().widgetTransparency)
        habitRepository.setWidgetTransparency(-5)
        assertEquals(0, habitRepository.getPreferencesOnce().widgetTransparency)
        habitRepository.setStrikeoutStyle(StrikeoutStyle.ZIGZAG)
        assertEquals(StrikeoutStyle.ZIGZAG, habitRepository.getPreferencesOnce().strikeoutStyle)
        assertEquals(4, habitSyncs)
    }

    @Test
    fun `task and habit titles strip control characters and enforce max length`() = runTest {
        val habitRepository = HabitRepository(
            appContext = context,
            habitDao = database.habitDao(),
            preferencesStore = WidgetPreferencesStore(context),
            onHabitWidgetSyncRequested = {},
        )

        val noisyTask = "  Pay\trent\u0000\nnow  " + "x".repeat(TaskRepository.MAX_TITLE_LENGTH + 50)
        assertTrue(repository.addTask(noisyTask))
        val savedTask = repository.getAllTasksOnce().first().title
        assertTrue(savedTask.startsWith("Pay rent now "))
        assertEquals(TaskRepository.MAX_TITLE_LENGTH, savedTask.length)
        assertFalse(savedTask.contains('\u0000'))
        assertFalse(savedTask.contains('\n'))

        val noisyHabit = "  Stretch\u0007\rdaily   " + "y".repeat(TaskRepository.MAX_TITLE_LENGTH + 30)
        assertTrue(habitRepository.addHabit(noisyHabit))
        val savedHabit = habitRepository.getAllHabitsOnce().first().title
        assertTrue(savedHabit.startsWith("Stretch daily "))
        assertEquals(TaskRepository.MAX_TITLE_LENGTH, savedHabit.length)
        assertFalse(savedHabit.contains('\u0007'))
        assertFalse(savedHabit.contains('\r'))
    }
}
