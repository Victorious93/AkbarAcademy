# Credits and third-party notices

Akbar Academy app code: Copyright 2026 Victorious. Licensed under the Apache License 2.0 (see `LICENSE`).

Only license-cleared content goes into this repo. Every text and library the app uses is listed here
and on the app's **Sources** screen.

## In the app now

| Piece | Author | License | Used for |
|---|---|---|---|
| [adhan-kotlin](https://github.com/batoulapps/adhan-kotlin) (`com.batoulapps.adhan:adhan2`) | Batoul Apps | MIT | Prayer times and Qibla direction |
| [kotlinx-datetime](https://github.com/Kotlin/kotlinx-datetime) (pulled in by adhan-kotlin) | JetBrains | Apache 2.0 | Date math inside adhan-kotlin |
| [kotlinx-serialization-json](https://github.com/Kotlin/kotlinx.serialization) | JetBrains | Apache 2.0 | Reads the lesson files |
| Kotlin standard library | JetBrains | Apache 2.0 | Language runtime |
| Jetpack Compose, Material 3, AndroidX Core/Activity/Lifecycle, DataStore, Core SplashScreen | Google / AOSP | Apache 2.0 | User interface and local settings |
| IANA time zone database (via the phone's java.time) | IANA | Public domain | List of time zones to pick from; no bundled lookup library |
| java.time `HijrahDate` (Umm al-Qura calendar tables) | Part of the Android platform | Platform | Calculated Hijri date |

## Quran text, translation, font and metadata

All files are in `app/src/main/assets/quran/`. They are **bundled exactly as downloaded** (a unit test checks their
SHA-256 so they cannot be changed by accident). The app only reads them.

| Piece | Exact edition and source | License | Notes |
|---|---|---|---|
| Quran text, Hafs, Uthmani | Tanzil Quran Text (Uthmani), **Version 1.1** (published Feb 2021), "Text (with aya numbers)" format, options: pause marks on, sajdah signs on, tatweel below superscript alefs on, rub-el-hizb signs off. Downloaded **Dec 14, 2026 (7:45 PM EST)** from `https://tanzil.net/pub/download/index.php?quranType=uthmani&outType=txt-2&marks=true&sajdah=true&tatweel=true&agree=true` (the form at https://tanzil.net/download/). File: `quran-uthmani.txt`, SHA-256 `6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f`. | Creative Commons Attribution 3.0. Terms: https://tanzil.net/docs/text_license | Copyright (C) 2007-2026 Tanzil Project. The required copyright notice stays at the top of the file and is shown in the app (Sources screen). The text is not changed. The app links to https://tanzil.net as the terms ask. |
| Quran metadata (surah names, ayah counts, Meccan/Medinan) | Tanzil `quran-data.xml` (metadata version 1.0, "(C) 2008-2009 Tanzil.info", license field "cc-by"), from `https://tanzil.net/res/text/metadata/quran-data.xml`, downloaded Dec 14, 2026. File: `quran-data.xml`, SHA-256 `8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a`. | CC BY (Tanzil) | Credited here and in the app. |
| English translation: Pickthall | "The Meaning of the Glorious Koran", Mohammed Marmaduke William Pickthall (1930), as supplied by Tanzil: ID `en.pickthall`, last update **Sep 4, 2010** (per the file header), "Text (with aya numbers)" format. Downloaded Dec 14, 2026 from `https://tanzil.net/trans/?transID=en.pickthall&type=txt-2` (list: https://tanzil.net/trans/). File: `en.pickthall.txt`, SHA-256 `4aabbfa9d96796f5a6b0217d2c39dce1a3084f772bf6f2650e37082a774e3cc7`. | See status below | No other English translation is in the app. |
| Arabic font: Amiri Quran | Version 1.003, from the Google Fonts repository: `https://github.com/google/fonts/tree/main/ofl/amiriquran` (upstream https://github.com/aliftype/amiri). File: `app/src/main/res/font/amiri_quran.ttf`, unchanged. Licence text: `third_party/amiri-quran/OFL.txt`. | SIL Open Font License 1.1 | Copyright 2010-2022 The Amiri Project Authors. Checked: it has a glyph for every character used in the Tanzil text (70 distinct characters). |

**Pickthall status.** [Likely] The translation is in the public domain: Pickthall died in 1936 and the book was first
published in 1930. [Certain] Tanzil's translations page says its translations are "for non-commercial purposes only"
and "cannot guarantee their authenticity and/or accuracy", and asks for a link back to https://tanzil.net/trans/ if more
than three translations are used (we use one). This is a free private test build, so that fits. Before any public
release, this should be checked again, and Tanzil's non-commercial note respected.

**A note on the Tanzil text.** [Certain] In Tanzil version 1.1, the Bismillah written in front of ayah 1 of every surah
except al-Fatiha and at-Tawbah is part of the same line as the ayah. The app shows it once as a heading and shows the
rest of the ayah under its number. The file is not edited. [Certain] In surahs 95 and 97, Tanzil's copy of that
Bismillah has an extra shadda on the first letter (ba). The heading shows the normal Bismillah from al-Fatiha, and the
file is left as Tanzil published it. We have not contacted Tanzil about it.

## Arabic lessons (Learn tab)

The lessons and quizzes in `app/src/main/assets/learn/` were **written in-house by Victorious**. No course material was copied.
They are drafts, waiting for a qualified teacher (see `docs/CONTENT_REVIEW.md`). There are no audio recordings.
Example ayahs are read from the bundled Tanzil text, unchanged, and shown in the Amiri Quran font (OFL, listed above).
The lessons are parsed with kotlinx-serialization-json (JetBrains, Apache 2.0).

## The 'amal of Medina guide and the sadl evidence page (Learn tab)

The English on these pages was **AI-written** (drafted for the app for Victorious). Every page is labelled
"Draft, teacher review pending, not a ruling" and every line is logged in `docs/CONTENT_REVIEW.md`. No rulings.
Modern books by Yasin Dutton and Umar F. Abd-Allah Wymann-Landgraf are named as further reading only; nothing is quoted.

Arabic source texts are in `app/src/main/assets/medina/sources/`. They are **cut word for word** from Arabic Wikisource
(the only change: the Wikisource template {{صل}} is written out as the character it shows, ﷺ U+FDFA) and SHA-256 pinned
by `MedinaContentTest`. The classical texts are public domain. The Wikisource transcriptions are licensed
**CC BY-SA 4.0** (Arabic Wikisource contributors), so these three files stay under CC BY-SA 4.0 (see
`third_party/wikisource/NOTICE.md`). Wikisource does not name the printed edition these pages were typed from.

| Text | Source page and revision | File and SHA-256 |
|---|---|---|
| Al-Layth ibn Sa'd's reply to Malik, as quoted by Ibn Qayyim al-Jawziyya (d. 751 AH) in *I'lam al-Muwaqqi'in*, part 3, section "رسالة الليث إلى مالك" (he quotes it from al-Fasawi's *al-Tarikh wa-l-Ma'rifa*) | https://ar.wikisource.org/wiki/إعلام_الموقعين/الجزء_الثالث , revision 107711 (https://ar.wikisource.org/w/index.php?oldid=107711) | `layth_reply_to_malik.txt` `ba600b46a9db3f10048acdead2de9b23a5be45abb5a3b3bc8383feb9fe2308e5` |
| *Sahih al-Bukhari*, Abu Humayd al-Sa'idi's description of the prayer, chapter "باب سنة الجلوس في التشهد", number 794 as shown on Wikisource | https://ar.wikisource.org/wiki/صحيح_البخاري/كتاب_صفة_الصلاة , revision 253001 (https://ar.wikisource.org/w/index.php?oldid=253001) | `bukhari_794_abu_humayd.txt` `725b4067c485ca7e3358d9e08151989dcfdc8a04aa828385a09592404173efca` |
| *Sahih al-Bukhari*, the man who prayed badly, chapter "باب وجوب القراءة للإمام والمأموم ...", number 724 as shown on Wikisource | same page and revision as above | `bukhari_724_man_who_prayed_badly.txt` `fab138051b4bf97dff3a1bf39458123a5c65fd5c80ac658886563b9f6c3acd20` |

**Source pending (shown in the app as an empty "Source pending" slot):** Malik's letter to al-Layth; the passage of
*al-Mudawwana* on qabd; reports in Ibn Abi Shayba's *Musannaf*; the argument from Medinan practice. Arabic Wikisource has
only page scans of *al-Mudawwana* and the *Musannaf*, and no free typed copy of Malik's letter was found.
**No English translation** of any source text is bundled: none has been license-cleared yet.

## Sounds

Adhan alerts use the phone's own notification sound. **No adhan recording is bundled.** A recording will only be
added if its license is clearly free, and it will be credited here and on the Sources screen.

## Art

The app icon (green glass crescent with a solid blue five-point star) and the splash art (neon crescent, star and
Medina mosque outline) are Akbar Academy's own approved artwork, owned by Victorious. They are used unchanged
(only resized or cropped). Source files: `docs/images/`.

## Planned, not in the app yet

Reciter audio (licensing still being checked), Warsh text, Muwatta, Ibn Ashir text, Quranic Arabic lesson material.

## Not allowed in this repo

Uncleared copyrighted texts (for example modern English Quran translations, the Bewley Risala,
uncleared Warsh or Muwatta translations), keystores, signing passwords, or any secrets.
