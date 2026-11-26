# StudyMate — Offline-first Android Study Planner

StudyMate is a Kotlin + Jetpack Compose Android app for phones and tablets. Study records are stored locally in Room; preferences use DataStore. The app does not need an account, API key, or network access for its core study tools.

## Included features

- **Dashboard:** today's checklist, daily completion progress, current task streak and the Monday–Sunday completion row.
- **Daily streak rule:** a day counts only when at least one task was planned for that local date and every task was checked by the end of that planned day. A task planned for tomorrow may be completed early; completing it after its planned day does not repair a missed day.
- **Planner:** add tasks for Today or Tomorrow, assign a subject and priority, check them off, or delete them.
- **Streak home-screen widget:** compact streak count, weekly completion marks, today's completed/planned count and optional tomorrow-plan count. It contains no fixed hourly or minute goal.
- **Daily reminder:** an inexact local 8:00 PM reminder, only when today's plan has unfinished tasks. Android notification permission is requested on Android 13+; reminder scheduling is restored after device restart.
- **Focus timer:** configurable focus, short-break and long-break durations; pause/resume/reset; a foreground notification and elapsed-realtime deadline.
- **Offline study coach:** explainable local heuristics for subject prioritization and suggested focus/break intervals. It is not a cloud LLM.
- **Insights & vault:** subject-wise focus analytics, CT/quiz result records and digital notes.
- **Appearance and layout:** dark mode by default, light-mode option, bottom navigation on phones and navigation rail on wider screens.

## Build configuration

The project uses Android Gradle Plugin 8.13.2, Gradle 8.13, Kotlin 2.3.21, JDK 17, compile/target SDK 36, Room 2.8.5, DataStore 1.2.0 and Glance AppWidget 1.2.0. The Compose BOM is pinned to 2026.06.01 so its Compose 1.11.x line remains compatible with this AGP/API 36 toolchain. Compose 1.12+ requires API 37 and AGP 9+, so do not change only the BOM without upgrading the rest of the toolchain.

## Replace the files in your existing GitHub repository (Windows)

1. Download this ZIP and use **Extract All**. Open the extracted `StudyMate-Android` folder.
2. In File Explorer, enable **View → Show → Hidden items** so the `.github` folder is visible. Do not omit it.
3. Open your existing `StudyMate` repository on GitHub and select **Code → Add file → Upload files**.
4. Drag **everything inside** `StudyMate-Android` into the upload area. Do not drag only the outer folder and do not upload only the ZIP. Keep the folder paths, especially `.github/workflows/android.yml`.
5. Commit the upload to the `main` branch. Files with the same paths are updated; new files are added.
6. Open **Actions → Build StudyMate APK**. Wait for a green check. If it fails, open the failed job and share its error section before editing more files.
7. In a successful run, find **Artifacts**, download `StudyMate-debug-apk`, and extract that artifact ZIP. The install file is `app-debug.apk`.
8. Transfer the APK to your Android phone and tablet, open it, and approve installation when Android asks. Install it separately on each device.
9. Open StudyMate once and allow notifications. Long-press the home screen → **Widgets** → **StudyMate Streak**, then place and resize the widget.

## What has been checked

The ZIP structure and file integrity, XML parsing, workflow YAML structure, and unit tests for the task-streak rules were checked. The full Android build has **not** been run in this environment because an Android SDK/Gradle installation and external package access are unavailable here. GitHub Actions must provide the final compile result; do not treat the ZIP check as proof that an APK has already built.

## Local build

Open the folder in Android Studio and allow Gradle sync. The included `gradlew` / `gradlew.bat` launch Gradle 8.13 from the official Gradle distribution service when run on a computer with internet access. Android SDK platform 36 and build-tools 36.0.0 are required.

## Data and device sync

The database is local to each installation. Phone and tablet data do not sync automatically. The Room migration from database version 1 to 2 adds the task completion timestamp without dropping existing records.

## Notes

- The 8:00 PM reminder uses Android's inexact repeating alarm API; delivery can be delayed by system power management.
- On Android 13+, notification permission must be allowed for visible reminders and timer notifications.
- The CI workflow runs unit tests and builds a debug APK. The Android build must succeed in GitHub Actions before installing.
