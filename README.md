# GlassSpace

GlassSpace is a minimalist, widget-first tasks and daily habit tracker app for Android. It combines a frosted glass interface with sticky-note accent themes, fast capture, a built-in streak calendar, and separate resizable home-screen widgets for checking off tasks and habits without opening the app.

> Status: early-stage local-first project

## Why GlassSpace?

Most productivity apps make you open the full app for small updates. GlassSpace is designed for quick actions:

- Add a task from the app, the home-screen widget, or the quick-add overlay.
- Check off a task directly from the widget.
- Tap a task in the widget to edit it.
- Keep the interface calm, compact, and visually focused.

## Features

- Create, edit, complete, and delete tasks.
- Local offline storage using Room.
- Resizable Android home-screen widget powered by Jetpack Glance.
- Direct task completion from the widget.
- Quick-add overlay that opens above the current screen.
- Expand and minimize widget layouts.
- Option to show or hide completed tasks in the widget.
- Six accent themes:
  - Amber Sticky
  - Obsidian
  - Sage Mint
  - Lavender
  - Coral Note
  - Sky Frost
- Persistent theme and widget preferences using DataStore.

## Screenshots

Screenshots will be added here as the UI stabilizes.

## Requirements

- Android 7.0 or newer (API 24+).
- Android Studio with the Android SDK configured.
- Android SDK 36 for the current project configuration.
- A Java runtime supported by the Android Gradle Plugin version used by this project.

The current project uses Gradle 9.3.1 through the Gradle wrapper.

## Build and run

Clone the repository:

```bash
git clone https://github.com/aghilanchandrasekaran-creator/GlassNote.git
cd GlassNote
```

Run the unit and Robolectric tests:

```bash
./gradlew test
```

Build a debug APK:

```bash
./gradlew assembleDebug
```

The generated APK will be placed under:

```text
app/build/outputs/apk/debug/
```

The repository currently provides the Unix-style `gradlew` wrapper. On Windows, run these commands through Git Bash or WSL, or generate the standard Windows wrapper before building from PowerShell.

## Add the widgets

1. Install and open GlassSpace.
2. Long-press an empty area of the Android home screen.
3. Choose **Widgets**.
4. Find **Tasks** or **Habits** under **GlassSpace**.
5. Drag it to the home screen and resize it as needed.

The app also includes a **Pin Widget** action on both the Tasks and Habits screens where the launcher supports Android's widget-pinning API.

## Architecture

GlassSpace is a native Kotlin Android app built with Jetpack Compose.

```text
Compose screens
      ↓
TaskViewModel
      ↓
TaskRepository
   ↙        ↘
Room       DataStore
database   preferences
      ↓
Jetpack Glance home-screen widget
```

Important modules:

- `app/src/main/java/com/example/ui/screens` — main Compose screen.
- `app/src/main/java/com/example/ui/quickadd` — quick-add and quick-edit overlay.
- `app/src/main/java/com/example/data/local` — Room entities, DAO, database, and preferences.
- `app/src/main/java/com/example/data/repository` — task operations and widget synchronization.
- `app/src/main/java/com/example/widget` — Jetpack Glance widget and widget actions.

## Privacy and data

The current task flow is local-first. Tasks and preferences are stored on the device. Cloud synchronization, account login, and collaboration are not currently implemented.

The project does not currently include a configured export/import workflow. Users should treat this version as an early-stage app until backup and data portability are added.

## Current limitations

GlassSpace intentionally focuses on a simple tasks and habits experience. It currently does not provide:

- Due dates or reminders.
- Recurring tasks.
- Priorities, labels, or projects.
- Search, filtering, or manual task ordering.
- Cross-device synchronization.
- JSON/CSV export and import.
- A published Play Store release.

## Roadmap

Planned improvements include:

1. Add undo support for deletion and clearing completed tasks.
2. Add due dates, reminders, recurring tasks, and priorities.
3. Add export/import and configure Android backup correctly.
4. Improve accessibility, localization, and large-font support.
5. Add broader widget, backup/restore, and process-death testing.
6. Publish signed releases with installation instructions and changelogs.

## Contributing

Contributions are welcome. Before opening a pull request:

1. Keep the widget fast and easy to use.
2. Add or update tests for behavior changes.
3. Verify the app on both a small and a large widget size.
4. Run `./gradlew test` locally.
5. Explain user-facing changes in the pull request description.

## License

No license file has been added yet. Until a license is included, the repository's code should not be assumed to be available for unrestricted reuse.
