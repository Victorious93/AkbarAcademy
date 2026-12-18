# Akbar Academy private Android test checklist

Use the exact APK from a successful Android CI run. The download contains the debug APK, its SHA-256 checksum and the tested source revision. This is a sideload test build, not a public release or a review of religious content.

## Automated checks

- Debug APK assembly and JVM tests.
- Android API 35 emulator: install that APK, launch Today, open Learn, and show the Maliki prayer study outline. No user accounts, location data or permissions are needed.

## Real phone checks (not covered by emulator smoke)

- [ ] Install as a test build on an authorized phone. Record Android version and source revision; avoid personal location in screenshots.
- [ ] Set a manual test location and time zone. Confirm the prayer times populate and the next prayer is highlighted.
- [ ] Test exact alarm and notification permissions independently. With both enabled, confirm the next enabled prayer alerts with the screen locked. Turn on an advance alert and confirm it does not replace the prayer-time alert.
- [ ] With a prayer alarm already scheduled, revoke exact-alarm access. Android cancels the pending exact alarm; reopen Akbar Academy to schedule the inexact fallback, which can arrive late. Regrant exact access and confirm there is no duplicate reminder.
- [ ] Reboot, unlock, and confirm the next enabled prayer still alerts. Change time zone and verify the updated schedule without duplicate alerts.
- [ ] With airplane mode enabled, open a surah, toggle English, and confirm Learn and the five-prayer study outline remain usable.
- [ ] Record pass, fail, or not run for each row. Do not treat a successful launch as alarm or reboot verification.

Before the first unlock after a reboot is not supported. A screen that locks again after the first unlock is a separate test.

Public release is separate. Keep the [teacher and reuse-clearance checklist](PRAYER_GUIDE_REVIEW.md) and [content review](CONTENT_REVIEW.md) in force.
