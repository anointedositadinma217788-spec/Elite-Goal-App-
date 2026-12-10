# Elite GOAL — native Android MVP

Minimal offline Android app for today, tomorrow and the following day. Java, native Android UI, no network or third-party runtime dependencies. Android 8.0+ (API 26).

Build using JDK 17, Gradle 8.9 and Android SDK 35: gradle :app:assembleDebug. GitHub Actions will produce a development-signed APK when the workflow succeeds.

Features: three-day planner, custom per-goal reminders, snooze, manual rollover, history, local storage. Enable notification and precise alarm permissions as needed. Android may delay alarms under battery restrictions. Carried goals start without reminders. Uninstalling removes local goals. Debug signing keys can differ between CI runners, so stable private signing is needed before distributing updates.

Source has not yet been compiled or device-tested. See ROADMAP.md and CHANGELOG.md.
