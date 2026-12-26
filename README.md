# أنس المسلم — Uns Al Muslim (Android)

An offline azkar app: morning, evening, sleep, after-prayer and daily azkar, with a tap counter, favorites, search, daily progress, and morning/evening reminder notifications.

**Website and download:** https://theraw3d.github.io/uns-al-muslim/  
The site's files are in `docs/`, and the APK is `docs/UnsAlMuslim.apk`.

## Build the APK

1. Install **Android Studio** (any recent version, Ladybug 2024.2 or newer) from developer.android.com/studio.
2. Unzip this folder, open Android Studio, choose **Open**, and select the `UnsAlMuslim` folder.
3. Wait for **Gradle sync** to finish. The first time, it downloads Gradle and the Android SDK, which takes a few minutes. If it asks to install SDK 35 or build tools, click **Install**.
4. Menu: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
5. When it finishes, click **locate**. The file is `app/build/outputs/apk/debug/app-debug.apk`.
6. Copy the APK to your phone and open it. Allow "install unknown apps" if asked.

To run it straight on your phone instead: turn on **Developer options → USB debugging**, plug the phone in, and press the green ▶ Run button.

## Before Google Play

- Create your own upload key: **Build → Generate Signed App Bundle / APK**, then upload the `.aab` file to Google Play. The release build in `app/build.gradle.kts` uses the debug key only for testing.
- Have the azkar texts and their tashkeel checked against a printed Hisn al-Muslim.
- Change `applicationId` in `app/build.gradle.kts` if you want a different package name. It can't change after you publish.

## Where things are

- `app/src/main/assets/www/index.html` — the whole app: screens, azkar texts (`SETS`), styles.
- `app/src/main/assets/www/fonts/` — Amiri, Aref Ruqaa and IBM Plex Sans Arabic, bundled so the app works offline.
- `app/src/main/java/com/unsalmuslim/app/` — Android code: `MainActivity` (the screen and the back button), `UnsBridge` (vibration, copy, reminders), `Reminders` and `ReminderReceiver` (notifications that repeat every day), and `BootReceiver` (sets the reminders again after a restart).
- `app/src/main/res/` — app name, colors, icon.
