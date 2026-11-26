# StudyMate — Start Here

This is an Android project ZIP, not an APK. GitHub Actions builds the APK after the source files are uploaded.

## 1. Extract

1. Download `StudyMate-Rebuilt-GitHub-Ready.zip`.
2. Right-click it in Windows File Explorer and choose **Extract All**.
3. Open the resulting `StudyMate-Android` folder.
4. Turn on **View → Show → Hidden items**. Confirm that `.github` is visible.

## 2. Replace your current GitHub project

1. Open your repository: https://github.com/saadobaid76-collab/StudyMate
2. Select **Code → Add file → Upload files**.
3. Drag every item *inside* the extracted `StudyMate-Android` folder into the upload area, including `.github`, `app`, `gradle`, and the root Gradle files.
4. Wait for upload to finish.
5. Commit to `main` with message `Replace StudyMate with rebuilt streak version`.

Do not upload the outer `StudyMate-Android` folder as a nested folder. The repository root should contain `app`, `gradle`, `.github`, `build.gradle.kts`, and `settings.gradle.kts`.

## 3. Build the APK

1. Open the repository's **Actions** tab.
2. Select **Build StudyMate APK**.
3. Open the newest run. A green check means the unit tests and debug APK build passed.
4. Under **Artifacts**, download `StudyMate-debug-apk`.
5. Extract the downloaded artifact ZIP. Locate `app-debug.apk`.

If the run fails, open the `build` job, expand **Run unit tests and build debug APK**, and share the error lines. Do not change several build files at once.

## 4. Install on Android

1. Transfer `app-debug.apk` to the phone.
2. Open it from Files and approve installation if Android requests it.
3. Repeat on the tablet.
4. Open StudyMate and allow notifications so the daily reminder can appear.
5. To add the widget, long-press the home screen → **Widgets** → **StudyMate Streak**.

## Important notes

- The ZIP contains source code and a GitHub build workflow. It is not a prebuilt APK.
- The Android build has not been executed locally in this environment. GitHub Actions is the compile check.
- Tasks, notes, scores, and streak history are stored locally on each device; the phone and tablet do not automatically sync.
- The daily streak counts a date only when at least one task was planned for that date and every planned task is completed by the end of that date. Tomorrow's tasks may be completed early.
- The 8:00 PM notification uses an inexact Android alarm, so power management may delay delivery.
