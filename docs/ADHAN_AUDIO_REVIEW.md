# Built-in adhan recordings: review before bundling

Goal: five distinct complete human recitations, selectable offline under Settings → Adhan alerts. The stock notification tone remains the default and advance reminders never play a full adhan. No audio is bundled by this document.

## Candidate recording sources (not approved audio)

These first-party uploader pages declare the listed licenses. The uploader's license covers only rights they hold; confirm the recording's provenance and any performance rights before bundling. Review each exact recording against its claimed act (adhan, not iqamah or mixed speech), confirm completeness and distinct recitations, and distinguish Fajr variants before giving names or assigning it to prayers.

| Candidate | Source declaration | Review |
| --- | --- | --- |
| [Aishatu98 — Muslim calling to prayer](https://commons.wikimedia.org/wiki/File:Muslim_calling_to_prayer.ogg) | Own work, CC0 1.0 | Check full recitation and opening/ending. |
| [Adam-synagda — Beautiful adhan](https://commons.wikimedia.org/wiki/File:Beautiful_adhan.ogg) | Own work, CC0 1.0 | Check clean playback and complete wording. |
| [Andrewler — Azan](https://commons.wikimedia.org/wiki/File:Azan.ogg) | Own work, CC BY-SA 4.0 | Retain attribution/license for the track and apply share-alike to any adaptation. |
| [Isaacayodele32 — Call to prayer](https://commons.wikimedia.org/wiki/File:Call_to_prayer.ogg) | Own field recording, CC BY-SA 4.0 | Confirm rights and that this is a complete, usable recitation rather than an excerpt. |
| [ejaz215 — call to prayer recorded at the Prophet’s Mosque](https://commons.wikimedia.org/wiki/File:33937_ejaz215_call-to-prayer-from-the-prophet-s-mo.ogg) | CC BY 3.0, original Freesound upload linked | Verify original page, performance rights and exact clip; no institutional endorsement. |
| [Redalemage — Marrakech Maghrib field recording](https://freesound.org/people/Redalemage/sounds/583206/) | CC0 1.0, firsthand recording described | Alternate: confirm availability through authorized download, enough clarity and a single complete voice. |

Exclude YouTube reuploads with no direct chain of rights, excerpts, synthetic voices, and iqamah. For each final asset record the exact revision/source, original and packaged SHA-256, creator credit, license, edits, duration, and any verified descriptive label. Keep required attribution with app copies and on the in-app credits screen.

## Android acceptance

- Show real previews with Stop; stop previews when leaving the screen. Persist the selected recording locally, with a clear return to phone tone.
- Select by prayer; preserve existing schedules and Android user notification settings. Do not play a full recording for advance reminders, sunrise, disabled alerts, or refused notification permissions. Do not request bypass of Do Not Disturb.
- Avoid unstable numeric resource URLs for saved channel sounds. Confirm the implementation respects Android settings after reboot and an app update. A preview playing does not prove alarm playback.
- Test lockscreen, reboot, revoked permission, overlapping preview/alert, and advance-vs-prayer separation. Do not describe a public release as ready until recording review and real-phone checks are complete.

## Preview implementation

The preview reads a release-controlled `adhan/catalog.tsv` asset with exactly five tab-separated rows (ID, display title, credit, SPDX license, packaged SHA-256, `STANDARD` or `FAJR`). Each ID maps to `adhan/<id>.ogg`. Invalid, duplicate or missing tracks hide the whole catalog. Tests use synthetic metadata and bytes; no tracks are included in this draft. Later sound routing must be implemented and verified independently; preview is not an alarm assignment.

## Routing safety

A recording's type must be reviewed before inclusion. Fajr only accepts a Fajr recording, and the other four prayers only accept a standard recording. The pure routing rule refuses advance alerts, sunrise, disabled alerts, or a missing explicit choice. The receiver and Android sound channel are **not wired** by this change. Do not use a full recording for reminders, replay a missed call, or programmatically raise notification volume or bypass Do Not Disturb.

## Source review checkpoint

Commons file history confirms original uploader declarations for Aishatu98 (15 July 2026, 21:28 UTC) and Adam-synagda (1 May 2022, 21:40 UTC), both CC0. These are strong shortlist candidates, but the pages do not classify Fajr or verify completeness. The original ejaz215 Freesound page could not be verified in this check; the Commons copy alone is not used for release clearance. No audio is cleared by this checkpoint.

### Original file checks

These two public originals were downloaded for review and decoded end to end without an FFmpeg error. This verifies the format and bytes, **not** completeness, prayer type, performance rights beyond the source declaration, or suitability. Neither is bundled.

| Source | Original bytes | Duration | Format | SHA-256 |
| --- | ---: | ---: | --- | --- |
| [Aishatu98](https://upload.wikimedia.org/wikipedia/commons/a/a9/Muslim_calling_to_prayer.ogg) | 820174 | 102.400 s | Ogg Vorbis, mono | `3b350bc210d657727578ed977e32323c06b63c2088c3ebcea9fc9afb7d487702` |
| [Adam-synagda](https://upload.wikimedia.org/wikipedia/commons/b/b0/Beautiful_adhan.ogg) | 1229032 | 154.018 s | Ogg Vorbis, stereo | `35fe06b08fe80505c550c33fed8a783fa9901ddc81ac884958b4be048f5b2a79` |

An opt-in is pinned to the prayer, recording ID and exact packaged checksum. Replacing a recording must not inherit a previous opt-in. The local settings schema is ready for that binding, but neither Settings nor the alarm receiver uses it yet.

### Two additional originals inspected

- [Aaqib Azeez recording](https://commons.wikimedia.org/wiki/File:The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3): uploader Atcovi identifies this as their own adhan and confirms CC0 in their [December 7, 2026 Commons discussion](https://commons.wikimedia.org/wiki/User_talk:Atcovi). Use the file's CC0 dedication, not permission granted to another app. Original MP3 decodes fully (86.544 s, stereo, 1,448,294 bytes, SHA-256 `0faa59e2028bbb2f60a670b53ec89ffcf628f3c195b43fb41d9bdbc99000c1b3`). If converted to the packaged format, record both hashes and the conversion; do not change pitch or cut wording.
- [Andrewler recording](https://commons.wikimedia.org/wiki/File:Azan.ogg): original version of September 3, 2022 at 01:36 UTC; own work, CC BY-SA 4.0. Original Ogg Vorbis decodes fully (183.484 s, stereo, 1,473,809 bytes, SHA-256 `2163ceafb8a05064a5ea5e1e0a7fac5fff958a21fcf830844d557d496b9b23c3`). Keep the creator credit and license and mark any changes.

Both still require a review of the complete words and Fajr classification. The Malmö Fajr video is a YouTube import, the Marrakech dawn field recording is noncommercial-only, and the two Mahfoudou entries discuss the adhan rather than establishing a usable complete recitation. None is a substitute for a cleared Fajr option.

For a future Android sound route, `AdhanSoundIdentity` builds a canonical versioned content URI from the exact catalog ID and digest. It must be resolved only against the verified packaged catalog. The provider is registered but not used by alerts. Android's notification channel tests must show that the system can read the sound after restart and that existing mute, channel settings and DND remain in effect. Installing this draft does not add a notification channel or change alerts.

### Fajr screening leads

- [Masmaa's morning recording in Cairo](https://www.masmaa.org/en/audio/morning-call-to-prayer-in-cairo) is marked CC0, but “morning” does not prove that the recording is a complete Fajr call. Verify provenance and wording before use.
- [Masmaa's Almaty Fajr recording](https://www.masmaa.org/en/archive?tag=call+to+prayer) is explicitly described as starting after the call began. Exclude it from the five full recitations.

### Prayer-specific selection in the draft

Both a Fajr recording and a standard recording are required in the same five-track catalog. Settings shows no preview or preferences unless every packaged recording verifies. With a verified catalog, users can preview tracks independently of saving a preference, choose a compatible recording for each of the five prayers, or reset that preference. Selecting or previewing does not change the current Android sound. Delivery, mute behavior, and physical-device playback remain separate acceptance gates.

The non-exported sound provider accepts read-only access to canonical versioned URIs for checksum-verified recordings only. No sound grant is issued in this draft; the manifest restricts possible future grants to the versioned sound route. The provider and Settings share the same immutable catalog validation. The synthetic descriptor test uses non-audio fixtures; it does not prove that a notification channel can play or keep a sound over reboot.
