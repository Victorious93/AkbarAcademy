# Akbar Academy

Akbar Academy: Maliki (school of Medina) prayer and learning app for Android, with Quran, Quranic Arabic and hadith. By Victorious.

**Status:** v0.1 in progress. Private test build only (sideload). No public release until licenses are cleared
and a qualified Maliki teacher has reviewed the fiqh lessons.

## What works so far (v0.1 foundation)

- **Today:** the five prayer times plus sunrise, worked out on the phone with adhan-kotlin. The next prayer is highlighted.
- **Defaults:** Muslim World League (Fajr 18°, Isha 17°). Asr = one shadow length (Maliki). Both can be changed in Settings.
- **Location:** from the phone (with permission) or typed in by hand. Saved only on the phone (DataStore).
- **Hijri date:** calculated (Umm al-Qura tables). It can differ by a day from local moon sighting, so there is a ±2 day adjustment.
- **Qibla:** bearing from true north plus a live compass.
- **Sources:** credits for every library and text.
- **Not yet:** adhan alerts (notifications), Quran reader, Arabic lessons, Ibn Ashir chapters, downloads.

## Principles

- Kotlin + Jetpack Compose, offline-first. No accounts, ads, or tracking. The app has no internet permission.
- Dark neon theme only (background #0B0F1A, neon green #00FF9C as the main accent, cyan-blue #00E5FF as the second accent). Never white backgrounds.
  All colors live in `app/src/main/java/com/victorious/akbaracademy/ui/theme/Color.kt`.
- Never ship uncleared copyrighted texts. Never invent rulings or hadith. Every ruling shows its source. No AI-generated fiqh.

## Build

Needs JDK 21 to run Gradle (adhan-kotlin 0.0.7 is compiled for Java 21; the app itself targets Java 17 bytecode) and the Android SDK (platform 35).

```
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/`. CI (GitHub Actions) builds it and runs the unit tests on every pull request.

## License

App code: Apache License 2.0 (see `LICENSE`). Third-party pieces: see `CREDITS.md`.
