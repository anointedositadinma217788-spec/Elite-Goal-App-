# Elite GOAL roadmap

- [x] Define concept, UI and features
- [x] Choose native Android, offline architecture
- [x] Create Android source
- [x] Connect GitHub and locate repository
- [x] Verify repository write access with initial commit
- [x] Verify complete source push (7e65f77)
- [x] Upload GitHub Actions configuration (739215a)
- [x] Verify GitHub Actions triggers builds
- [x] Resolve obsolete SDK package error (827b312); build #2 passed SDK and Gradle setup
- [x] Compile APK and verify signature (build #2)
- [x] Retrieve APK artifact (build #2)
- [ ] Install and test APK on phone
- [ ] Test goal creation, editing, deletion and completion
- [ ] Test three-day limit, midnight refresh and rollover
- [ ] Test offline persistence and history
- [ ] Test custom reminders, snooze, permissions and reboot
- [ ] Fix bugs, optimize and release stable 1.0

No Codex. Native Android, black/amber/white, no server.

## Version 1.1 — visual refinement
- [x] User confirmed v1.0 runs on Android.
- [x] Implement condensed typography, softer contrast, spacing and card elevation.
- [x] Verify v1.1 APK compilation and signing (build #3, 48619547897).
- [x] Retrieve v1.1 APK artifact.
- [ ] Test v1.1 UI and upgrade compatibility on phone.

## Version 1.1.1 — reminder reliability
- [x] User reported missing notifications.
- [x] Audit permission, alarm scheduling, notification channel and delivery bookkeeping.
- [x] Add permission guidance, channel diagnostics, immediate and one-minute alarm tests, overdue recovery, optional daily check-in.
- [x] Verify APK compile and signing (build #4, 48665192687).
- [x] Retrieve v1.1.1 APK artifact and extract APK (16465380259).
- [ ] Test notifications on actual Android phone with screen locked, including snooze and reboot.
- [ ] Configure stable private signing; earlier debug keys differ, do not uninstall with unbacked goals.

## Version 1.2.0 — Attention Engine
- [x] User confirmed v1.1.1 reminder delivery works on phone; normal notification was not noticeable while busy.
- [x] Implement prominent default alert, original 4-second tone, stronger vibration, per-goal Normal/Focus/Elite channels and mode migration.
- [x] Implement bounded single-player repeat sessions, acknowledgment, snooze, swipe dismissal, stop-all control, diagnostics and mode tests.
- [x] Compile and verify APK in CI (build #5, 48731911889).
- [x] Retrieve APK artifact 16494639119; verify archive SHA-256 and extract APK.
- [ ] On-device tests: heads-up while scrolling/video, sound/vibration, locked-screen alerts, DND/mute, stop/snooze, simultaneous alarms, reboot and OEM battery settings.
- [ ] Stable signing and optional cloud backup remain separate work.

## Version 1.3.0 — Countdown Engine
- [x] Plan approved: 60, 30, 10, 5 and 2 minute prep alerts plus final reminder.
- [x] Implement per-goal default-on checkboxes, saved stage mask, next-stage scheduling, late alert coalescing and live system chronometer.
- [x] Integrate recovery on app resume, boot and time changes; cancel prep on completion, deletion, snooze or reschedule. Viewing prep does not acknowledge final alarm.
- [x] Add pure Java countdown math regression tests to CI.
- [x] Verify build #6 (48734018533), countdown math tests and APK signature; retrieve artifact 16496043902 and verify SHA-256 and APK integrity.
- [ ] Device tests: five alert timings, deep sleep/Doze, reboot catch-up, simultaneous goals, edit and completion, notifications while scrolling, and final Attention modes.
- [ ] Persistent signing still pending.
