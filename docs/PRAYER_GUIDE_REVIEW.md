# Maliki How to Pray — content and release checklist

This module is a review-ready study outline, **not an approved Salah manual**. No AI-authored rulings, full prayer sequences, required/recommended classifications, or illustrations are bundled. The topic order is a curriculum index, not a prescription. Offline instruction is intentionally withheld.

## Source reading (links only)

- Ibn Abi Zayd al-Qayrawani, Al-Risala, prayer chapter, English translation by Aisha Bewley: https://aishabewley.org/rispray (translation not copied or relicensed).
- Ramzy Ajem, *The Revealed Path: First Instructions on Worship According to the School of Imam Malik*, Zayed House for Islamic Culture, 2010, Part II chapter 7, printed pp. 26–33: https://www.muslimteacher.ca/uploads/5/0/4/5/50457327/2_maliki_revealedpath_ramzyajem.pdf#page=21 (all rights reserved; seek permission for reproduction).
- Guiding Helper Foundation, *The Guiding Helper*, 2001–2002, Song 12: https://data.nur.nu/Kutub/English/Ibn-3Ashir_Guiding-Helper.pdf (the work permits unaltered duplication; do not assume this allows extracts or adaptations).

The app opens an external browser only when the user selects a reference; no internet permission is added.

## Teacher deliverables

- [ ] Identify the precise Maliki sources and relied-upon positions, including legitimate differences within the school.
- [ ] Author preparation lessons (purity, time, Qibla, wudu, intention, clothing and place).
- [ ] Author independent complete, ordered walkthroughs for each of the five daily prayers; specify rak'ah transitions, recitation, sittings, and ending.
- [ ] Explain where sadl, qabd and Qunut fit, noting differences without disparaging other schools.
- [ ] Clarify obligatory, sunnah, recommended acts, common mistakes and sujud al-sahw.
- [ ] Verify Arabic, transliterations and translations, including all recitations.
- [ ] Review disability adaptations, congregational prayer, adult beginners and accessibility.
- [ ] Supply or approve original illustrations for each posture before they are bundled.
- [ ] Document authorship, precise page/section citation, reuse permission, reviewer and review date for each topic.
- [ ] Check every rendered screen against the approved material.
- [ ] Update the lesson sequence/schema and the draft-only unit test together after approval.

## Content schema

`app/src/main/assets/prayer_guide/guide.json` contains reference metadata, topic names, modules and an optional lessons array. A lesson requires moduleId, topicId, body, citation, reuseClearance, author, reviewer and reviewedOn, with optional arabicRecitation and transliteration. Incomplete entries are not displayed. The metadata gate is technical only: it cannot establish religious authority or validate a license by itself. Do not populate until a qualified Maliki teacher has reviewed it and content reuse is cleared.

UI verification: Learn → How to pray → select each prayer → browse topics → open previous/next and verify back navigation. Verify the app remains usable offline, and external sources open only on explicit choice. Confirm no blank or unapproved instruction is shown.
