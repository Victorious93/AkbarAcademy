# Credits and third-party notices

Akbar Academy app code: Copyright 2026 Victorious. Licensed under the Apache License 2.0 (see `LICENSE`).

Only license-cleared content goes into this repo. Every text and library the app uses is listed here
and on the app's **Sources** screen.

## In the app now

| Piece | Author | License | Used for |
|---|---|---|---|
| [adhan-kotlin](https://github.com/batoulapps/adhan-kotlin) (`com.batoulapps.adhan:adhan2`) | Batoul Apps | MIT | Prayer times and Qibla direction |
| [kotlinx-datetime](https://github.com/Kotlin/kotlinx-datetime) (pulled in by adhan-kotlin) | JetBrains | Apache 2.0 | Date math inside adhan-kotlin |
| Kotlin standard library | JetBrains | Apache 2.0 | Language runtime |
| Jetpack Compose, Material 3, AndroidX Core/Activity/Lifecycle, DataStore, Core SplashScreen | Google / AOSP | Apache 2.0 | User interface and local settings |
| IANA time zone database (via the phone's java.time) | IANA | Public domain | List of time zones to pick from; no bundled lookup library |
| java.time `HijrahDate` (Umm al-Qura calendar tables) | Part of the Android platform | Platform | Calculated Hijri date |

## Sounds

Adhan alerts use the phone's own notification sound. **No adhan recording is bundled.** A recording will only be
added if its license is clearly free, and it will be credited here and on the Sources screen.

## Art

The app icon (green glass crescent with a solid blue five-point star) and the splash art (neon crescent, star and
Medina mosque outline) are Akbar Academy's own approved artwork, owned by Victorious. They are used unchanged
(only resized or cropped). Source files: `docs/images/`.

## Planned, not in the app yet

| Piece | License | Notes |
|---|---|---|
| Tanzil Quran text (Hafs) | CC BY 3.0 | Will be used unchanged, credited, with a link to https://tanzil.net |
| Pickthall English translation | To be confirmed before it is added | Credit and license note will be added with the Quran reader |

## Not allowed in this repo

Uncleared copyrighted texts (for example modern English Quran translations, the Bewley Risala,
uncleared Warsh or Muwatta translations), keystores, signing passwords, or any secrets.
