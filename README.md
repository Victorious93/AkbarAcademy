<p align="center">
  <img src="docs/images/splash-medina.jpg" alt="Akbar Academy: neon crescent, star and Medina mosque" width="420">
</p>

<h1 align="center">Akbar Academy</h1>

<p align="center">
  <img src="docs/images/icon.png" alt="Akbar Academy app icon" width="96">
</p>

Akbar Academy is a Muslim prayer and learning app for Android that teaches according to the school of Medina
(the Maliki madhhab). It brings together prayer times, the Qibla, the Hijri date, the Quran, Quranic Arabic and,
later, Maliki lessons with every ruling tied to its source. Offline-first, with no accounts, ads or tracking. By Victorious.

## Theme colors

| Role | Color |
|---|---|
| Background (always dark, never white) | `#0B0F1A` |
| Main accent (primary) | neon green `#00FF9C` |
| Second accent (secondary) | cyan-blue `#00E5FF` |

All app colors live in one file: `app/src/main/java/com/victorious/akbaracademy/ui/theme/Color.kt`.

**Status:** v0.1 in progress. Private test build only (sideload). No public release until licenses are cleared
and a qualified Maliki teacher has reviewed the fiqh lessons.

## What works so far (v0.1 foundation)

- **Today:** the five prayer times plus sunrise, worked out on the phone with adhan-kotlin. The next prayer is highlighted.
- **Defaults:** Muslim World League (Fajr 18°, Isha 17°). Asr = one shadow length (Maliki). Both can be changed in Settings.
- **Location:** from the phone (with permission) or typed in by hand. Saved only on the phone (DataStore).
- **Hijri date:** calculated (Umm al-Qura tables). It can differ by a day from local moon sighting, so there is a ±2 day adjustment.
- **Qibla:** bearing from true north plus a live compass.
- **Quran:** all 114 surahs offline. Tanzil Hafs (Uthmani) text, unchanged, with Pickthall's English under each ayah on request. Adjustable text size (Amiri Quran font), and it remembers where you stopped.
- **Sources:** credits for every library and text.
- **Look:** approved app icon (adaptive icon plus legacy and round icons) and the Medina splash screen.
- **Adhan alerts:** a notification at each prayer time (exact alarms), with an on/off switch per time. All five prayers on, sunrise off. Optional advance notice (5, 10, 15 or 30 minutes) applies to all enabled prayers except sunrise. Advance notices default to off and may be skipped in device idle. The original prayer alarm remains independent. Each prayer can opt into separate Android sound and vibration controls. No adhan recording is bundled. They are set again after a reboot, clock change or time zone change.
- **Time zone:** for a place typed in by hand, pick its time zone from the phone's own list (works offline).
- **Learn tab:** four offline Arabic units (letters, sounds, marks, 20 first words) with quizzes and saved scores. Written in-house, draft until a teacher reviews them (see docs/CONTENT_REVIEW.md). Text only, no audio.
- **'Amal of Medina guide (Learn tab):** short history guide (AI-written English, labelled "Draft, teacher review pending, not a ruling") plus a sadl evidence page. Arabic source texts are word for word from Arabic Wikisource (CC BY-SA 4.0), hash-pinned; sources not yet cleared show as "Source pending". No rulings.
- **How to pray (Learn tab):** Maliki study outline with separate Fajr, Dhuhr, Asr, Maghrib and Isha modules, topic navigation, offline Quran practice with English toggle, Arabic reports and prayer-specific Al-Risala links. Offline step-by-step instructions and illustrations are held until teacher review and reuse clearance. No AI-written fiqh.
- **Not yet:** reciter audio, Ibn Ashir chapters, approved prayer-guide instructions, downloads.

## Principles

- Kotlin + Jetpack Compose, offline-first. No accounts, ads, or tracking. The app has no internet permission.
- Dark neon theme only (see Theme colors above). Never white backgrounds.
- Never ship uncleared copyrighted texts. Never invent rulings or hadith. Every ruling shows its source. No AI-generated fiqh.

## Build

Needs JDK 21 to run Gradle (adhan-kotlin 0.0.7 is compiled for Java 21; the app itself targets Java 17 bytecode) and the Android SDK (platform 35).

```
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/`. CI (GitHub Actions) builds it and runs the unit tests on every pull request.

## License

App code: Apache License 2.0 (see `LICENSE`). Third-party pieces: see `CREDITS.md`.

## Security checks

`.github/workflows/security-scan.yml` scans for committed secrets (gitleaks, full git history) and known-vulnerable dependencies (osv-scanner, plus direct Gradle dependencies) on every pull request, on pushes to `main` and weekly. It is report-only: findings show as warnings and in the run summary, with secret values redacted, and never block a merge.
