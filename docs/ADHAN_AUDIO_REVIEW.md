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
