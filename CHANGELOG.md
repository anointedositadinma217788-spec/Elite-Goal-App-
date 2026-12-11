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

## 1.1.1 (versionCode 3) — reminder hotfix
- User reported no notifications. Android 14 exact alarm permission defaults to denied; app previously did not guide users to grant it when saving a timed goal. Blocked channels could be recorded as delivered. Corrected permission workflow and channel validation; add explicit sound/vibration on initial channel creation, preserve existing user channel preferences.
- Recover overdue same-day reminders while app is open/resumed, without marking blocked notifications delivered. Add immediate notification and 60-second alarm tests and optional daily planning reminder (off by default). Native local notifications, no API key or backend.
- Actual device failure cause not independently reproduced; OEM battery controls, DND and force-stop remain possible. APK build and device delivery tests pending. Signing continuity still not configured.

- Build #4 (48665192687) succeeded: APK compiled and signature verified in CI. Artifact 16465380259 downloaded and APK extracted; ZIP integrity and manifest/DEX presence checked. Actual notification delivery and signing continuity remain unverified on device.

## 1.2.0 (versionCode 4) — Attention Engine
- Stronger default Normal alert: goal title first, original four-second tone, patterned vibration and high-importance channel, with migration of lowered/muted legacy channel behavior. Android retains final control over banners, sound and volume.
- Opt-in per-goal Focus and Elite. Initial OS notification, then single-player foreground audio bursts around 5s, 60s and 180s; Elite adds a final burst near 285s, with hard 300s session cap. Focus bursts up to 10s, Elite up to 15s. No forced full-screen UI or DND/volume bypass. Concurrent extra bursts skipped, not stacked. Initial OS channel sounds remain platform-controlled. If foreground playback is denied, initial notification still works.
- Start now, Achieved, snooze, swipe dismissal and Stop all terminate repeats; Start does not mark complete. Mode choice saved offline; existing goals default Normal. Added per-mode settings and tests. Original v1.1.1 confirmed working by user; new build/device tests pending. Permanent signing unresolved.

- Build #5 (48731911889) succeeded. CI APK signature verification passed; artifact 16494639119 retrieved, SHA-256 matches GitHub digest, archive integrity checked, APK contains manifest, DEX and bundled attention tone. APK size 904065 bytes. Physical-device testing and stable signing remain pending.

## 1.3.0 (versionCode 5) — Countdown Engine
- Added 60/30/10/5/2-minute preparation alerts, all selected by default per timed goal, with distinct actual-time messages and system countdown chronometer where Android displays it. Preparation uses the Normal channel; final alarm retains selected intensity.
- Persisted enabled and handled stages by due time. Newly saved/rescheduled goals skip already elapsed stages; migrated existing future goals begin with remaining stages. Recovery collapses overdue unseen stages into one current alert, never emits preparation alerts after due time. Final message reports minutes late when applicable. Snooze schedules only final reminder. Prep notification opens the goal day without acknowledging the final alarm.
- Cancelled prep alarms and notification on goal completion/deletion/reschedule or final alarm; one next-stage alarm per goal; Android Doze and OEM restrictions still limit short interval guarantees. No cloud service or full-screen interruption. CI math tests added; device timing and persistent signing unverified.

- Build #6 (48734018533) succeeded; countdown scheduling math test step, APK compilation and signature verification passed. Artifact 16496043902 downloaded; archive SHA-256 matches GitHub, archive and APK ZIP integrity passed; manifest and DEX present. APK size 907541 bytes. Device timing and stable signing remain pending.
