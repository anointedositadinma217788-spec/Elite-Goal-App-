# Changelog

## 1.0.0 (versionCode 1) — development
- Native Android MVP source: rolling three-day planning, local storage, progress, history, custom scheduled reminders and manual rollover.
- Initial repository commit 4642185 confirms write access.
- Compilation, APK availability and device tests pending.

- Source pushed to main: 7e65f77.
- APK build workflow uploaded: 739215a.
- GitHub Actions run not confirmed at initial check; manual dispatch may be necessary.

- Build #1 (48610413589) failed before compilation: setup-android v3 requested the obsolete SDK package `tools`.
- Build #2 fix: commit 827b312 uses Ubuntu 24.04 runner's preinstalled SDK, installing required packages only if missing. APK result pending.

- Build #2 (48610941052) succeeded; debug APK compiled, signature verified, artifact uploaded and retrieved. Device testing pending.

## 1.1.0 (versionCode 2) — visual refinement
- User confirmed first APK works on phone.
- Barlow Condensed SemiBold headings, Oswald Medium titles, Inter body, Lora Italic accents; bundled OFL notices.
- Darker background, amber accents, subtle borders, elevated surfaces, improved spacing, updated date cards and completed goal treatment.
- Goal logic, storage and reminder engine unchanged. Build and device testing pending.

- Build #3 (48619547897) succeeded; APK signature verified and artifact 16439063804 retrieved. Phone testing and upgrade compatibility pending.
