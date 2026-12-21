# Content review: Learn tab (Quranic Arabic, units 1 to 4)

**Status: DRAFT, teacher review pending.** Every unit below was written in-house for Akbar Academy. No course material was copied.
No fiqh rulings are in these units. There are no audio recordings (text only).

How to review: read each unit, mark what is wrong or unclear, and send the notes back. The source files are plain JSON in
`app/src/main/assets/learn/`, so a fix is a text edit. This page is generated from those files.

| File | Content |
|---|---|
| `unit1_letters.json` | Unit 1: the 28 letters |
| `unit2_sounds.json` | Unit 2: sounds and places of speech |
| `unit3_marks.json` | Unit 3: short vowels and marks |
| `unit4_words.json` | Unit 4: 20 first words |
| `quizzes.json` | All quiz questions (147 questions, 10 are drawn at random per quiz) |

## Points where a teacher's eye is most needed

- Unit 1: the English sound descriptions of each letter (for example ح, ع, ق, ض, ظ), and the idea that some teachers count hamza (ء) as a 29th letter.
- Unit 2: the makharij groups (open space, throat 6, tongue 18, lips 4, nose) and the simple "tongue tip / back / side" sub-groups. The seven "heavy" letters خ ص ض غ ط ق ظ.
- Unit 3: the madd text. Only the maddah sign and the idea of stretching are given; exact lengths are deliberately left to a teacher.
- Unit 4: the meaning given for each word, especially من (a particle with more than one meaning), the name الله (no root shown on purpose, because scholars differ), and the roots.
- All example ayah references. The app shows the Tanzil text of each, and a unit test checks that the word really occurs in the ayah.


## Unit 1: The Letters

The 28 letters of the Arabic alphabet, their names, and how they change shape inside a word.

_Status: Draft, teacher review pending_

Arabic is written from right to left. There are 28 letters, and nearly all of them are consonants. Some teachers also count the hamza (ء) as its own letter; it is taught with the sounds in Unit 2.

Most letters change shape depending on where they sit in a word: alone (isolated), at the start (initial), in the middle (medial) or at the end (ending). The long dash (ـ) in the pictures shows where the letter joins its neighbour.

Six letters never join to the letter after them: ا د ذ ر ز و. After one of these, the next letter starts fresh, in its initial or isolated shape.

In the names below, a capital first letter (Haa, Saad, Daad, Taa, Zaa) marks the heavier or deeper letter, so it is not confused with its lighter twin (haa, seen, daal, taa, zaay or dhaal).

| # | Letter | Name | Transliteration | Alone | Start | Middle | End | Joins forward | Sound (plain words) |
|---|---|---|---|---|---|---|---|---|---|
| 1 | ا | ألف | alif | ا | ا | ـا | ـا | **no** | Not a consonant here: it stretches the sound "aa" after a fatha. At the start of a word it is the seat of a hamza. |
| 2 | ب | باء | baa | ب | بـ | ـبـ | ـب | yes | Like "b" in "bat". |
| 3 | ت | تاء | taa | ت | تـ | ـتـ | ـت | yes | Like "t" in "tin", with the tongue tip touching just behind the upper front teeth. |
| 4 | ث | ثاء | thaa | ث | ثـ | ـثـ | ـث | yes | Like "th" in "think". The tongue tip touches the edge of the upper front teeth. |
| 5 | ج | جيم | jeem | ج | جـ | ـجـ | ـج | yes | Like "j" in "jam". |
| 6 | ح | حاء | Haa | ح | حـ | ـحـ | ـح | yes | A breathy sound from the middle of the throat, tighter than English "h". Like breathing on a cold glass to fog it. |
| 7 | خ | خاء | khaa | خ | خـ | ـخـ | ـخ | yes | Like "ch" in Scottish "loch": a rough, airy sound from the back of the throat. |
| 8 | د | دال | daal | د | د | ـد | ـد | **no** | Like "d" in "dog". |
| 9 | ذ | ذال | dhaal | ذ | ذ | ـذ | ـذ | **no** | Like "th" in "this". |
| 10 | ر | راء | raa | ر | ر | ـر | ـر | **no** | A rolled or tapped "r", the tongue tip flicks the roof of the mouth. |
| 11 | ز | زاي | zaay | ز | ز | ـز | ـز | **no** | Like "z" in "zoo". |
| 12 | س | سين | seen | س | سـ | ـسـ | ـس | yes | Like "s" in "sit". |
| 13 | ش | شين | sheen | ش | شـ | ـشـ | ـش | yes | Like "sh" in "ship". |
| 14 | ص | صاد | Saad | ص | صـ | ـصـ | ـص | yes | A heavy "s": the mouth is fuller and the back of the tongue is raised. |
| 15 | ض | ضاد | Daad | ض | ضـ | ـضـ | ـض | yes | A heavy "d"-like sound, made with the side of the tongue. The mouth is full. |
| 16 | ط | طاء | Taa | ط | طـ | ـطـ | ـط | yes | A heavy "t": the mouth is fuller than for ت. |
| 17 | ظ | ظاء | Zaa | ظ | ظـ | ـظـ | ـظ | yes | A heavy "th" as in "this": the mouth is fuller than for ذ. |
| 18 | ع | عين | ayn | ع | عـ | ـعـ | ـع | yes | A deep, voiced squeeze in the middle of the throat. English has no matching sound. |
| 19 | غ | غين | ghayn | غ | غـ | ـغـ | ـغ | yes | A voiced, gargling sound from the back of the throat, a little like the French "r". |
| 20 | ف | فاء | faa | ف | فـ | ـفـ | ـف | yes | Like "f" in "fan". |
| 21 | ق | قاف | qaaf | ق | قـ | ـقـ | ـق | yes | A deep "k" made at the very back of the tongue. The mouth is full. |
| 22 | ك | كاف | kaaf | ك | كـ | ـكـ | ـك | yes | Like "k" in "kit". |
| 23 | ل | لام | laam | ل | لـ | ـلـ | ـل | yes | Like "l" in "lamp". |
| 24 | م | ميم | meem | م | مـ | ـمـ | ـم | yes | Like "m" in "man". |
| 25 | ن | نون | noon | ن | نـ | ـنـ | ـن | yes | Like "n" in "net". |
| 26 | ه | هاء | haa | ه | هـ | ـهـ | ـه | yes | A light breath, like "h" in "hat". |
| 27 | و | واو | waaw | و | و | ـو | ـو | **no** | As a consonant, like "w" in "we". It also makes the long "uu". |
| 28 | ي | ياء | yaa | ي | يـ | ـيـ | ـي | yes | As a consonant, like "y" in "yes". It also makes the long "ii". |

## Unit 2: Sounds and Places of Speech

Where each letter is made (makharij), and the letters English speakers often mix up.

_Status: Draft, teacher review pending_

This unit is text only. There are no audio recordings in the app yet, so please listen to a qualified teacher or to recitation to hear each sound. Nothing here replaces a teacher.

### Where letters are made (makharij)

Makhraj (plural makharij) means "exit point". It is the place in the mouth or throat where a letter is made. This is a simple first map. Your teacher will add the finer points.

- **The open space (al-jawf)** (ا و ي): The three long vowels (aa, uu, ii) flow out through the open space of the mouth and throat. No part of the tongue or lips closes anywhere.
- **The throat (al-halq)** (ء ه ع ح غ خ): Six letters, in three steps from deep to near the mouth. Deepest: ء ه. Middle: ع ح. Nearest the mouth: غ خ.
- **The tongue (al-lisan)** (ق ك ج ش ي ض ل ن ر ط د ت ص س ز ظ ذ ث): Eighteen letters, the biggest group. Back of the tongue: ق ك. Middle of the tongue: ج ش ي. Side of the tongue: ض. Tip of the tongue: ل ن ر. Tip against the gum behind the upper front teeth: ط د ت. Tip near the lower front teeth: ص س ز. Tip against the edge of the upper front teeth: ظ ذ ث.
- **The lips (ash-shafatan)** (ف ب م و): ف: the inside of the lower lip touches the edge of the upper front teeth. ب م و: both lips are used.
- **The nose (al-khayshum)** (ن م): A humming sound (ghunnah) comes through the nose. You hear it in م and ن, most clearly when they are doubled (مّ نّ).
- **Two letters, two jobs** (و ي): و and ي are long vowels when they stretch a vowel (uu, ii). They are consonants (w, y) when they start a sound, as in the English words "we" and "yes".

### Heavy and light letters

Seven letters are said "heavy": the mouth is fuller and the back of the tongue rises. They are: خ ص ض غ ط ق ظ. All the other letters are light. Many mix-ups below are a light letter against its heavy twin.


### Letters English speakers often mix up

Each pair or group below is described in words only. Listen to a teacher to hear the difference.

- **Haa (ح) and haa (ه)** (ح / ه): ه is a light breath, like the "h" in "hat". ح comes from the middle of the throat and is tighter and rougher, like breathing on a glass to fog it.
- **Ayn (ع) and hamza (ء)** (ع / ء): ء (hamza) is a short stop of air in the throat, like the break in "uh-oh". ع is a deep, voiced squeeze in the middle of the throat. The air keeps flowing while you say it.
- **Qaaf (ق) and kaaf (ك)** (ق / ك): ك is like the English "k". ق is made further back, at the very back of the tongue, and the mouth is fuller. It is deeper and heavier.
- **Saad (ص) and seen (س)** (ص / س): س is the light "s" of "sit". ص is a heavy "s": the mouth is fuller and the back of the tongue is raised.
- **Daad (ض) and daal (د)** (ض / د): د is the light "d" of "dog", with the tongue tip behind the upper teeth. ض is heavy and is made with the side of the tongue, so the mouth is full.
- **Taa (ط) and taa (ت)** (ط / ت): ت is the light "t" of "tin". ط is a heavy "t": the mouth is full and the back of the tongue is raised.
- **Zaa (ظ), dhaal (ذ) and zaay (ز)** (ظ / ذ / ز): ذ is the "th" of "this", tongue tip at the edge of the upper teeth. ظ is the same place but heavy, with a full mouth. ز is the plain "z" of "zoo": the tongue stays behind the teeth, not at their edge.
- **Thaa (ث) and seen (س)** (ث / س): ث is the "th" of "think", tongue tip at the edge of the upper teeth. س is the "s" of "sit": the tongue stays behind the teeth.
- **Ghayn (غ) and khaa (خ)** (غ / خ): Both come from the back of the throat. خ is rough and airy, like the "ch" of "loch". غ is the voiced partner: a gargling sound, a little like the French "r".


## Unit 3: Short Vowels and Marks

The small marks that tell you how to say each letter: fatha, kasra, damma, sukun, shadda, tanween, long vowels and madd.

_Status: Draft, teacher review pending_

Arabic letters are consonants. Small marks above or below them (called tashkeel or harakat) give the vowel sounds. The Quran is written with these marks, so learning them lets you read it. The letter ب (b) is used for most examples below.

### The three short vowels

Each short vowel is a small mark. It is said quickly, without stretching.

- **Fatha** (بَ): A small slanted line above the letter. Sound: a short "a", as in "about". بَ = ba.
- **Kasra** (بِ): A small slanted line below the letter. Sound: a short "i", as in "sit". بِ = bi.
- **Damma** (بُ): A small curl above the letter, like a tiny و. Sound: a short "u", as in "put". بُ = bu.

### Sukun, shadda and tanween

- **Sukun** (بْ): A small circle above the letter. It means no vowel: the letter is said on its own and runs into the next sound. Example: مَنْ = man.
- **Shadda** (بّ): A small mark like a tiny letter "w" above the letter. It means the letter is doubled: said twice, with a short pause on the join. Example: رَبَّ = rab-ba.
- **Fathatan (tanween)** (بً): Two fatha marks. They add an "n" sound at the end of a word: "an". It is usually written with an alif after the letter. Example: كِتَابًا = kitaaban.
- **Kasratan (tanween)** (بٍ): Two kasra marks, below the letter. They add "in" at the end of a word. Example: كِتَابٍ = kitaabin.
- **Dammatan (tanween)** (بٌ): Two damma marks. They add "un" at the end of a word. Example: كِتَابٌ = kitaabun.

### Long vowels

A long vowel is a short vowel held longer, by adding a helper letter after it. The helper letter carries no vowel mark of its own.

- **Alif after fatha** (بَا): Fatha + ا makes a long "aa", as in "father". بَا = baa.
- **Waw after damma** (بُو): Damma + و makes a long "uu", as in "moon". بُو = buu.
- **Ya after kasra** (بِي): Kasra + ي makes a long "ii", as in "see". بِي = bii.
- **Small alif (dagger alif)** (هَٰذَا): A tiny alif written above a letter. It also makes a long "aa". You will see it often in the Quran. Example: هَٰذَا = haadhaa.

### Madd (stretching)

Madd means "stretching". The long vowels above are held longer than the short ones.

- **The madd sign** (آ): A wavy sign above an alif (آ) stands for a hamza followed by a long "aa", a stretched alif. Example: آمَنَ = aamana.
- **More madd rules**: Further kinds of madd, with exact lengths, belong to tajweed lessons and should be learned with a qualified teacher. They are not in this unit.


## Unit 4: First Words

Twenty very common words of the Quran, each with its meaning, root letters and an example ayah.

_Status: Draft, teacher review pending_

These words appear again and again in the Quran. Each card shows the meaning, the root letters (where the word has one) and one ayah where the word is found. The ayah text is the Tanzil text, shown exactly as it is in the Quran reader. A "root" is the group of usually three letters that carries the core idea of a family of words, for example ك ت ب (writing) gives kitaab (book).

Meanings are short helps, not translations of the whole ayah. Words are shown in the form they take in the example ayah, with "al-" (the) where it is there.

| # | Word | Transliteration | Meaning | Root | Type | Example ayah | Note |
|---|---|---|---|---|---|---|---|
| 1 | الله | Allah | Allah, the one God | none shown | name | 1:1 | Scholars differ about whether this name has a root, so none is shown. |
| 2 | رب | rabb | Lord; master | ر ب ب | noun | 1:2 |  |
| 3 | كتاب | kitaab | book; the Book | ك ت ب | noun | 2:2 |  |
| 4 | يوم | yawm | day | ي و م | noun | 1:4 |  |
| 5 | قال | qaala | he said | ق و ل | verb (past) | 2:30 |  |
| 6 | قل | qul | Say! (a command to one person) | ق و ل | verb (command) | 112:1 |  |
| 7 | من | min | from (it can also mean "who" or "whoever") | none shown | particle | 2:8 | A small word with no root. Which meaning it has depends on the sentence. |
| 8 | في | fii | in | none shown | particle | 2:10 |  |
| 9 | على | alaa | on; upon | none shown | particle | 2:5 |  |
| 10 | إلى | ilaa | to; towards | none shown | particle | 2:14 |  |
| 11 | هو | huwa | he | none shown | pronoun | 2:29 |  |
| 12 | لا | laa | no; not | none shown | particle | 2:2 |  |
| 13 | الذين | alladhiina | those who | none shown | pronoun | 2:3 |  |
| 14 | الحمد | al-hamd | the praise | ح م د | noun | 1:2 |  |
| 15 | الرحمن | ar-Rahmaan | the All-Merciful | ر ح م | name / attribute | 1:3 |  |
| 16 | الرحيم | ar-Rahiim | the Ever-Merciful | ر ح م | name / attribute | 1:3 |  |
| 17 | هدى | hudan | guidance | ه د ي | noun | 2:2 |  |
| 18 | الأرض | al-ard | the earth | أ ر ض | noun | 2:11 |  |
| 19 | السماء | as-samaa | the sky; the heaven | س م و | noun | 2:19 |  |
| 20 | آمن | aamana | he believed | أ م ن | verb (past) | 2:285 |  |

## Quizzes

Each quiz draws 10 questions at random from the unit pool, with the answer choices shuffled. Every question has exactly one correct answer (checked by a unit test). The correct answer is marked with a tick.

### Unit 1 quiz (60 questions)

- `u1-001` What is the name of this letter? [ا]  → meem / dhaal / khaa / **✓ alif**
- `u1-002` What is the name of this letter? [ب]  → zaay / ayn / ghayn / **✓ baa**
- `u1-003` What is the name of this letter? [ت]  → waaw / Haa / **✓ taa** / alif
- `u1-004` What is the name of this letter? [ث]  → laam / alif / Zaa / **✓ thaa**
- `u1-005` What is the name of this letter? [ج]  → Daad / **✓ jeem** / ghayn / waaw
- `u1-006` What is the name of this letter? [ح]  → Taa / Zaa / **✓ Haa** / dhaal
- `u1-007` What is the name of this letter? [خ]  → baa / **✓ khaa** / meem / Daad
- `u1-008` What is the name of this letter? [د]  → ghayn / yaa / raa / **✓ daal**
- `u1-009` What is the name of this letter? [ذ]  → Haa / kaaf / **✓ dhaal** / daal
- `u1-010` What is the name of this letter? [ر]  → qaaf / jeem / thaa / **✓ raa**
- `u1-011` What is the name of this letter? [ز]  → **✓ zaay** / Zaa / haa / dhaal
- `u1-012` What is the name of this letter? [س]  → Saad / Zaa / **✓ seen** / laam
- `u1-013` What is the name of this letter? [ش]  → **✓ sheen** / khaa / Haa / faa
- `u1-014` What is the name of this letter? [ص]  → alif / Daad / laam / **✓ Saad**
- `u1-015` What is the name of this letter? [ض]  → **✓ Daad** / dhaal / meem / Saad
- `u1-016` What is the name of this letter? [ط]  → alif / **✓ Taa** / qaaf / noon
- `u1-017` What is the name of this letter? [ظ]  → qaaf / **✓ Zaa** / baa / daal
- `u1-018` What is the name of this letter? [ع]  → thaa / yaa / **✓ ayn** / khaa
- `u1-019` What is the name of this letter? [غ]  → **✓ ghayn** / faa / raa / Zaa
- `u1-020` What is the name of this letter? [ف]  → haa / Saad / ayn / **✓ faa**
- `u1-021` What is the name of this letter? [ق]  → faa / **✓ qaaf** / Saad / meem
- `u1-022` What is the name of this letter? [ك]  → taa / **✓ kaaf** / qaaf / faa
- `u1-023` What is the name of this letter? [ل]  → faa / **✓ laam** / khaa / Haa
- `u1-024` What is the name of this letter? [م]  → faa / qaaf / **✓ meem** / ayn
- `u1-025` What is the name of this letter? [ن]  → alif / raa / **✓ noon** / sheen
- `u1-026` What is the name of this letter? [ه]  → taa / Daad / **✓ haa** / jeem
- `u1-027` What is the name of this letter? [و]  → kaaf / **✓ waaw** / noon / jeem
- `u1-028` What is the name of this letter? [ي]  → Haa / jeem / thaa / **✓ yaa**
- `u1-029` Which is the initial (start of a word) form of م ?  → **✓ مـ** / هـ / شـ / كـ
- `u1-030` Which is the initial (start of a word) form of ن ?  → بـ / طـ / ثـ / **✓ نـ**
- `u1-031` Which is the initial (start of a word) form of ظ ?  → هـ / سـ / **✓ ظـ** / تـ
- `u1-032` Which is the initial (start of a word) form of ل ?  → عـ / **✓ لـ** / ضـ / غـ
- `u1-033` Which is the initial (start of a word) form of غ ?  → **✓ غـ** / لـ / صـ / تـ
- `u1-034` Which is the medial (middle of a word) form of ش ?  → **✓ ـشـ** / ـكـ / ـنـ / ـجـ
- `u1-035` Which is the medial (middle of a word) form of ت ?  → **✓ ـتـ** / ـمـ / ـنـ / ـظـ
- `u1-036` Which is the medial (middle of a word) form of م ?  → ـلـ / **✓ ـمـ** / ـسـ / ـقـ
- `u1-037` Which is the medial (middle of a word) form of خ ?  → ـتـ / ـشـ / ـسـ / **✓ ـخـ**
- `u1-038` Which is the medial (middle of a word) form of ح ?  → ـبـ / ـمـ / **✓ ـحـ** / ـضـ
- `u1-039` Which is the ending (end of a word) form of ش ?  → **✓ ـش** / ـق / ـه / ـح
- `u1-040` Which is the ending (end of a word) form of ق ?  → ـش / **✓ ـق** / ـت / ـن
- `u1-041` Which is the ending (end of a word) form of م ?  → **✓ ـم** / ـك / ـب / ـج
- `u1-042` Which is the ending (end of a word) form of ل ?  → **✓ ـل** / ـع / ـص / ـن
- `u1-043` Which is the ending (end of a word) form of ه ?  → ـع / **✓ ـه** / ـظ / ـض
- `u1-044` Where in a word does this form of ث appear? [ثـ]  → Alone / End of a word / **✓ Start of a word** / Middle of a word
- `u1-045` Where in a word does this form of ف appear? [فـ]  → Middle of a word / Alone / **✓ Start of a word** / End of a word
- `u1-046` Where in a word does this form of خ appear? [ـخ]  → **✓ End of a word** / Middle of a word / Start of a word / Alone
- `u1-047` Where in a word does this form of ق appear? [ـق]  → Middle of a word / **✓ End of a word** / Alone / Start of a word
- `u1-048` Where in a word does this form of ص appear? [صـ]  → Middle of a word / **✓ Start of a word** / Alone / End of a word
- `u1-049` Where in a word does this form of ج appear? [ـجـ]  → **✓ Middle of a word** / End of a word / Alone / Start of a word
- `u1-050` Where in a word does this form of ك appear? [كـ]  → **✓ Start of a word** / Alone / End of a word / Middle of a word
- `u1-051` Where in a word does this form of ح appear? [ـح]  → Start of a word / Middle of a word / Alone / **✓ End of a word**
- `u1-052` Which of these letters does NOT join to the letter after it?  → ت / ظ / **✓ ا** / ك
- `u1-053` Which of these letters does NOT join to the letter after it?  → ف / **✓ د** / ن / ي
- `u1-054` Which of these letters does NOT join to the letter after it?  → **✓ ذ** / ص / ل / ظ
- `u1-055` Which of these letters does NOT join to the letter after it?  → س / ت / **✓ ر** / ب
- `u1-056` Which of these letters does NOT join to the letter after it?  → **✓ ز** / ع / ي / س
- `u1-057` Which of these letters does NOT join to the letter after it?  → ط / ق / ه / **✓ و**
- `u1-058` Which of these letters DOES join to the letter after it?  → **✓ ظ** / ا / ر / ز
- `u1-059` Which of these letters DOES join to the letter after it?  → ذ / د / ز / **✓ ب**
- `u1-060` Which of these letters DOES join to the letter after it?  → ا / و / ذ / **✓ م**

### Unit 2 quiz (22 questions)

- `u2-001` Which part of the mouth or throat do the letters ء ه ع ح غ خ come from?  → **✓ The throat** / The lips / The nose / The tongue tip
- `u2-002` Which letters are made with the lips?  → ج ش ي / ء ه / **✓ ف ب م و** / ق ك
- `u2-003` Which letters are made at the very back of the tongue?  → ل ن ر / **✓ ق ك** / ب م / ف و
- `u2-004` Where does the humming sound called ghunnah come through?  → **✓ The nose** / The lips / The teeth / The throat
- `u2-005` Which letters are made with the tongue tip against the edge of the upper front teeth?  → **✓ ظ ذ ث** / ق ك / ب م / ء ه
- `u2-006` Which are the three long vowels that flow out through the open space of the mouth?  → ق ك غ / ف م ن / ب ت ث / **✓ ا و ي**
- `u2-007` Which letter is the HEAVY one?  → **✓ ص** / س / ش / ز
- `u2-008` Which letter is the HEAVY one?  → ث / ت / **✓ ط** / د
- `u2-009` Which letter is the HEAVY one?  → ز / **✓ ظ** / ر / ذ
- `u2-010` Which letter is the HEAVY one?  → ن / د / ت / **✓ ض**
- `u2-011` Which letter is the light breath, like the "h" of "hat"?  → **✓ ه** / ح
- `u2-012` Which letter is the short stop of air in the throat, like the break in "uh-oh"?  → **✓ ء** / ع
- `u2-013` Which letter is the deep, voiced squeeze in the middle of the throat?  → **✓ ع** / ء
- `u2-014` Which letter is made at the very back of the tongue, deeper and heavier than English "k"?  → **✓ ق** / ك
- `u2-015` Which letter has the "th" sound of "think"?  → **✓ ث** / س / ذ
- `u2-016` Which letter has the "th" sound of "this" (light)?  → **✓ ذ** / ظ / ز
- `u2-017` Which letter has the plain "z" sound of "zoo"?  → **✓ ز** / ظ / ذ
- `u2-018` Which letter is rough and airy, like the "ch" of "loch"?  → **✓ خ** / غ
- `u2-019` Which letter is the gargling, voiced one?  → خ / **✓ غ**
- `u2-020` Which letter is the light "s" of "sit"?  → ص / **✓ س**
- `u2-021` Which letter is the light "d" of "dog"?  → ض / **✓ د**
- `u2-022` Which letter is the heavy "t"?  → **✓ ط** / ت

### Unit 3 quiz (31 questions)

- `u3-001` Which sound does this make? [بُ]  → **✓ bu** / ba / bi
- `u3-002` Which sound does this make? [تُ]  → ti / ta / **✓ tu**
- `u3-003` Which sound does this make? [مُ]  → **✓ mu** / mi / ma
- `u3-004` Which sound does this make? [كَ]  → ku / ki / **✓ ka**
- `u3-005` Which sound does this make? [لِ]  → **✓ li** / lu / la
- `u3-006` Which sound does this make? [نَ]  → ni / **✓ na** / nu
- `u3-007` Which sound does this make? [سُ]  → si / **✓ su** / sa
- `u3-008` Which sound does this make? [دِ]  → da / **✓ di** / du
- `u3-009` Which sound does this make? [رُ]  → ri / **✓ ru** / ra
- `u3-010` Which sound does this make? [فُ]  → **✓ fu** / fi / fa
- `u3-011` Which sound does this make? [جَ]  → ju / ji / **✓ ja**
- `u3-012` Which sound does this make? [زِ]  → za / **✓ zi** / zu
- `u3-013` Which mark is a fatha?  → بِ / **✓ بَ** / بُ / بْ
- `u3-014` Which mark is a kasra?  → **✓ بِ** / بَ / بُ / بّ
- `u3-015` Which mark is a damma?  → بِ / بْ / بَ / **✓ بُ**
- `u3-016` Which mark is a sukun (no vowel)?  → **✓ بْ** / بَ / بُ / بّ
- `u3-017` Which mark is a shadda (doubling)?  → بِ / بَ / بْ / **✓ بّ**
- `u3-018` What does a sukun tell you?  → The letter is doubled / **✓ The letter has no vowel** / The vowel is long / Add an "n" sound
- `u3-019` What does a shadda tell you?  → Add an "n" sound / **✓ The letter is doubled** / The letter has no vowel / The vowel is short
- `u3-020` What do the double marks of tanween add at the end of a word?  → **✓ An "n" sound** / A long "aa" / Nothing / A doubled letter
- `u3-021` Which ending is dammatan, giving "un"?  → بً / بٍ / بْ / **✓ بٌ**
- `u3-022` Which ending is kasratan, giving "in"?  → **✓ بٍ** / بً / بّ / بٌ
- `u3-023` Which ending is fathatan, giving "an"?  → بْ / **✓ بً** / بٍ / بٌ
- `u3-024` Which sound does this make? [بَا]  → buu / bii / **✓ baa** / ba
- `u3-025` Which sound does this make? [بُو]  → **✓ buu** / bu / bii / baa
- `u3-026` Which sound does this make? [بِي]  → baa / buu / **✓ bii** / bi
- `u3-027` Which helper letter follows a kasra to make a long "ii"?  → و / **✓ ي** / ء / ا
- `u3-028` Which helper letter follows a damma to make a long "uu"?  → **✓ و** / ي / ء / ا
- `u3-029` Which helper letter follows a fatha to make a long "aa"?  → ء / و / **✓ ا** / ي
- `u3-030` What does the word madd mean?  → Silence / Doubling / Joining / **✓ Stretching**
- `u3-031` What does the wavy sign above an alif (آ) stand for?  → An "n" sound / **✓ A hamza and a stretched long "aa"** / A doubled letter / No vowel

### Unit 4 quiz (34 questions)

- `u4-001` What does this word mean? [الله]  → to / the earth / he / **✓ God**
- `u4-002` What does this word mean? [رب]  → the Ever-Merciful / he / **✓ Lord** / the All-Merciful
- `u4-003` What does this word mean? [كتاب]  → Lord / in / from / **✓ book**
- `u4-004` What does this word mean? [يوم]  → guidance / from / **✓ day** / the earth
- `u4-005` What does this word mean? [قال]  → **✓ he said** / he / the praise / Say!
- `u4-006` What does this word mean? [قل]  → **✓ Say!** / to / the All-Merciful / he believed
- `u4-007` What does this word mean? [من]  → Lord / he / **✓ from** / he said
- `u4-008` What does this word mean? [في]  → guidance / Say! / **✓ in** / the All-Merciful
- `u4-009` What does this word mean? [على]  → **✓ on** / he believed / the earth / Say!
- `u4-010` What does this word mean? [إلى]  → Say! / no / not / **✓ to** / God
- `u4-011` What does this word mean? [هو]  → to / guidance / from / **✓ he**
- `u4-012` What does this word mean? [لا]  → he said / he / the Ever-Merciful / **✓ no / not**
- `u4-013` What does this word mean? [الذين]  → **✓ those who** / no / not / the earth / day
- `u4-014` What does this word mean? [الحمد]  → God / the earth / to / **✓ the praise**
- `u4-015` What does this word mean? [الرحمن]  → God / day / **✓ the All-Merciful** / no / not
- `u4-016` What does this word mean? [الرحيم]  → **✓ the Ever-Merciful** / the All-Merciful / he believed / in
- `u4-017` What does this word mean? [هدى]  → **✓ guidance** / no / not / he / from
- `u4-018` What does this word mean? [الأرض]  → **✓ the earth** / no / not / on / the All-Merciful
- `u4-019` What does this word mean? [السماء]  → **✓ the sky** / God / from / the Ever-Merciful
- `u4-020` What does this word mean? [آمن]  → the All-Merciful / to / **✓ he believed** / the praise
- `u4-021` Which word means "God"?  → **✓ الله** / الرحيم / هو / إلى
- `u4-022` Which word means "guidance"?  → **✓ هدى** / قال / الرحمن / الله
- `u4-023` Which word means "book"?  → **✓ كتاب** / هدى / الرحمن / قال
- `u4-024` Which word means "he"?  → آمن / الحمد / **✓ هو** / السماء
- `u4-025` Which word means "Say!"?  → الذين / **✓ قل** / هدى / آمن
- `u4-026` Which word means "he believed"?  → الحمد / إلى / **✓ آمن** / هو
- `u4-027` Which word means "the All-Merciful"?  → الحمد / **✓ الرحمن** / آمن / إلى
- `u4-028` Which word means "he said"?  → **✓ قال** / على / الذين / هدى
- `u4-029` Which are the root letters of this word? [قال]  → أ ر ض / **✓ ق و ل** / ي و م / ر ب ب
- `u4-030` Which are the root letters of this word? [رب]  → ك ت ب / **✓ ر ب ب** / أ ر ض / ح م د
- `u4-031` Which are the root letters of this word? [هدى]  → س م و / ي و م / **✓ ه د ي** / أ ر ض
- `u4-032` Which are the root letters of this word? [كتاب]  → **✓ ك ت ب** / ر ح م / أ م ن / ح م د
- `u4-033` Which are the root letters of this word? [يوم]  → س م و / أ م ن / **✓ ي و م** / ر ب ب
- `u4-034` Which are the root letters of this word? [الأرض]  → **✓ أ ر ض** / ك ت ب / س م و / ه د ي

<!-- medina-guide: generated by gen_medina_review.py -->

# Content review: the 'amal of Medina guide and the sadl evidence page

**Status: every English line below is AI-written (drafted for the app by Grok Bot for Victorious). Label shown in the app on every page: "Draft, teacher review pending, not a ruling".** Nothing here is a ruling. A qualified Maliki teacher must review all of it before any public release.

Files: `app/src/main/assets/medina/guide.json`, `sadl.json`, `sources.json`, and the bundled Arabic source texts in `app/src/main/assets/medina/sources/` (word for word, SHA-256 pinned by `MedinaContentTest`).

## Teacher checklist

- [ ] Each guide page: is the history correct, fair, and free of any ruling? (pages listed below)
- [ ] The list of the Seven Fuqaha and the note on the seventh name.
- [ ] The description of transmitted vs. reasoned 'amal and the examples given (adhan, sa' and mudd).
- [ ] The short summary of al-Layth's reply on the "letters" page matches the Arabic.
- [ ] Sadl page: the intro and the one-line note on qabd are neutral and accurate.
- [ ] Each included source text: right passage, right chapter and number, and suitable to show.
- [ ] Each "source pending" slot: supply a source that is free to bundle, or confirm it should stay empty.
- [ ] Approve or supply English translations (none are bundled; all show "English translation pending").

## Guide pages (AI-written English)

### What is the 'amal of Medina?  (`what`)

_Label: Draft, teacher review pending, not a ruling_

> 'Amal ahl al-Madina (عمل أهل المدينة) means "the practice of the people of Medina": the way the people of knowledge in Medina actually did things, as it was handed down and kept up in the city of the Prophet ﷺ.

> Imam Malik ibn Anas lived and taught in Medina all his life. In his Muwatta he often says what the practice in Medina was, next to the hadith reports and the sayings of the Companions.

> For Malik, and for the scholars of the school named after him, this practice is one of the ways the Sunna is known.

> This guide explains the idea and its history only. It does not give rulings. For anything you act on, ask a qualified Maliki teacher.

### Why Imam Malik relied on it  (`why`)

_Label: Draft, teacher review pending, not a ruling_

> Medina is where the Prophet ﷺ lived his last ten years, where much of the Quran came down, and where many of his Companions lived and died. Their children and students carried on what they had seen.

> As later Maliki writers describe it, Malik held that a practice kept up by a whole city, generation after generation, can be a strong witness to the Sunna, in some cases stronger than a report passed on by single narrators.

> Malik wrote about this to al-Layth ibn Sa'd, the leading scholar of Egypt. Al-Layth's reply survives and is shown below, word for word, in Arabic. Malik's own letter is not shown yet (see the source pending slot).

Sources shown on this page: `malik_letter`, `layth_reply`

### 'Amal and hadith reports  (`hadith`)

_Label: Draft, teacher review pending, not a ruling_

> A hadith report tells what the Prophet ﷺ said or did, passed on through a named chain of people. A report that comes through only one or a few people at each step is called khabar al-wahid.

> Most of the time there is no conflict: the practice of Medina and the reports agree, and the Muwatta puts them side by side.

> Maliki scholars discuss what to do when a single-narrator report and the settled practice of Medina seem to differ. Many Maliki writers explain that Malik gave weight to the practice in such cases, because they saw the practice itself as a living transmission from the Prophet ﷺ.

> This was debated in Malik's own time and after. Al-Layth ibn Sa'd, and later al-Shafi'i, questioned parts of this approach, and the other schools weigh these sources differently. A teacher can explain the details.

### Kinds of 'amal  (`kinds`)

_Label: Draft, teacher review pending, not a ruling_

> Later Maliki scholars, for example Qadi 'Iyad in Tartib al-Madarik, describe two main kinds of Medinan practice.

> Transmitted practice ('amal naqli): things the people of Medina did from the time of the Prophet ﷺ and passed on by doing them openly, generation after generation. Examples often given are the call to prayer (adhan) and the measures called the sa' and the mudd.

> Reasoned practice ('amal ijtihadi): views the scholars of Medina reached by their own careful reasoning (ijtihad), after the time of the Prophet ﷺ.

> Maliki scholars give the transmitted kind great weight. They differ among themselves about how much weight the reasoned kind carries. A teacher can explain where the lines are drawn.

### The people  (`people`)

_Label: Draft, teacher review pending, not a ruling_

> The Seven Fuqaha (the seven jurists) of Medina were leading scholars among the Tabi'un, the generation after the Companions. They are usually listed as Sa'id ibn al-Musayyib, 'Urwa ibn al-Zubayr, al-Qasim ibn Muhammad ibn Abi Bakr, Kharija ibn Zayd ibn Thabit, 'Ubayd Allah ibn 'Abd Allah ibn 'Utba ibn Mas'ud and Sulayman ibn Yasar. Lists differ on the seventh: Abu Bakr ibn 'Abd al-Rahman, Salim ibn 'Abd Allah ibn 'Umar or Abu Salama ibn 'Abd al-Rahman.

> Rabi'a ibn Abi 'Abd al-Rahman (d. 136 AH), called Rabi'at al-Ra'y, was one of Malik's main teachers in Medina.

> Malik ibn Anas (d. 179 AH) was the imam of Medina in his time and wrote the Muwatta. The Maliki school is named after him.

> Al-Layth ibn Sa'd (d. 175 AH) was the leading scholar of Egypt and wrote to Malik about the practice of Medina.

### The letters of Malik and al-Layth  (`letters`)

_Label: Draft, teacher review pending, not a ruling_

> From al-Layth's reply we can see what Malik had written: that people follow the people of Medina, the city of the Hijra where the Quran came down.

> In his reply, al-Layth agrees that Medina and its scholars deserve great respect. He also points out that many Companions went out to Egypt, Syria and Iraq, taught the Quran and Sunna there, and used their own reasoning, and he gives examples where he did not follow the Medinan view.

> The reply is shown below in Arabic, word for word, with its source. An English translation is pending.

Sources shown on this page: `malik_letter`, `layth_reply`

Guide summary (AI-written): A short guide to the practice ('amal) of the people of Medina: what it is, why Imam Malik relied on it, and the people behind it. History and ideas only, no rulings.

Further reading (named only, never quoted): Yasin Dutton, *The Origins of Islamic Law: The Qur'an, the Muwatta' and Madinan 'Amal* (Curzon Press, 1999); Umar F. Abd-Allah Wymann-Landgraf, *Malik and Medina: Islamic Legal Reasoning in the Formative Period* (Brill, 2013)

## Sadl evidence page

_Label: Draft, teacher review pending, not a ruling_

> Sadl (سدل) means letting the hands hang down at the sides while standing in prayer. Qabd (قبض) means holding them, one over the other. _(AI-written)_

> This page only gathers source texts that are named when sadl is discussed. Each one is shown word for word with where it comes from, or as a source pending slot when no free copy could be checked. The page does not tell you what to do: ask a qualified Maliki teacher. _(AI-written)_

> The Hanafi, Shafi'i and Hanbali schools hold qabd, and another narration within the Maliki school also holds qabd. _(AI-written, neutral line on the other view)_

## Every source item

| Item | Used on | Status | Citation / reason | Bundled file and SHA-256 |
|---|---|---|---|---|
| Malik's letter to al-Layth ibn Sa'd (`malik_letter`) | guide: why, guide: letters | pending | **Source pending.** Malik's letter is reported in classical books (for example Qadi 'Iyad's Tartib al-Madarik), but no typed copy that is clearly free to bundle was found. Arabic Wikisource does not have it. A teacher or a cleared source is needed. | none |
| Al-Layth ibn Sa'd's reply to Malik (`layth_reply`) | guide: why, guide: letters | included | I'lam al-Muwaqqi'in 'an Rabb al-'Alamin, Ibn Qayyim al-Jawziyya (d. 751 AH). Part 3, section headed رسالة الليث إلى مالك. Ibn al-Qayyim quotes it from al-Fasawi's al-Tarikh wa-l-Ma'rifa, through Yahya ibn 'Abd Allah ibn Bukayr, as the first lines show.. Number: No number (a letter, quoted in full in this section). Edition: Arabic Wikisource typed text, page "إعلام الموقعين/الجزء الثالث", revision 107711 (saved 2009-11-21 UTC). The page does not name the printed edition it was typed from. Bundled word for word; the only change is that the Wikisource template {{صل}} is written out as the character it shows on the page (U+FDFA). https://ar.wikisource.org/w/index.php?oldid=107711. License: Underlying text: public domain (classical work, author died centuries ago). Wikisource transcription: Creative Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0), by Arabic Wikisource contributors. | `layth_reply_to_malik.txt` `ba600b46a9db3f10048acdead2de9b23a5be45abb5a3b3bc8383feb9fe2308e5` |
| al-Mudawwana: Malik's view of qabd in the obligatory prayer (`mudawwana_qabd`) | sadl | pending | **Source pending.** Arabic Wikisource has only page scans of al-Mudawwana al-Kubra, with no typed text, and no other copy that is clearly free to bundle was found. The passage could not be checked word for word, so it is not shown. | none |
| Musannaf of Ibn Abi Shayba: reports of early Medinans praying with hands down (`ibn_abi_shayba_sadl`) | sadl | pending | **Source pending.** Arabic Wikisource has only page scans of the Musannaf of Ibn Abi Shayba, with no typed text, and no other copy that is clearly free to bundle was found. The reports could not be confirmed word for word, so none are shown. | none |
| Abu Humayd al-Sa'idi describes the Prophet's prayer (`abu_humayd`) | sadl | included | Sahih al-Bukhari, Muhammad ibn Isma'il al-Bukhari (d. 256 AH). The book titled كتاب صفة الصلاة on Wikisource, chapter باب سنة الجلوس في التشهد. Number: 794 (the number shown on the Wikisource page; other printings may number it differently). Edition: Arabic Wikisource typed text, page "صحيح البخاري/كتاب صفة الصلاة", revision 253001 (saved 2018-04-02 UTC). The page does not name the printed edition it was typed from. Bundled word for word; the only change is that the Wikisource template {{صل}} is written out as the character it shows on the page (U+FDFA). https://ar.wikisource.org/w/index.php?oldid=253001. License: Underlying text: public domain (classical work, author died centuries ago). Wikisource transcription: Creative Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0), by Arabic Wikisource contributors. | `bukhari_794_abu_humayd.txt` `725b4067c485ca7e3358d9e08151989dcfdc8a04aa828385a09592404173efca` |
| The man who prayed badly (`man_who_prayed_badly`) | sadl | included | Sahih al-Bukhari, Muhammad ibn Isma'il al-Bukhari (d. 256 AH). The book titled كتاب صفة الصلاة on Wikisource, chapter باب وجوب القراءة للإمام والمأموم في الصلوات كلها في الحضر والسفر وما يجهر فيها وما يخافت. Number: 724 (the number shown on the Wikisource page; other printings may number it differently). Edition: Arabic Wikisource typed text, page "صحيح البخاري/كتاب صفة الصلاة", revision 253001 (saved 2018-04-02 UTC). The page does not name the printed edition it was typed from. Bundled word for word; the only change is that the Wikisource template {{صل}} is written out as the character it shows on the page (U+FDFA). https://ar.wikisource.org/w/index.php?oldid=253001. License: Underlying text: public domain (classical work, author died centuries ago). Wikisource transcription: Creative Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0), by Arabic Wikisource contributors. | `bukhari_724_man_who_prayed_badly.txt` `fab138051b4bf97dff3a1bf39458123a5c65fd5c80ac658886563b9f6c3acd20` |
| The argument from the practice of Medina (`medinan_practice_argument`) | sadl | pending | **Source pending.** No source text was found that is clearly free to bundle and states this argument word for word (for example from a Maliki book). The app does not write this argument in its own words. A teacher should supply the source and its words. | none |

AI-written notes on included items (shown with the label):
- `abu_humayd`: Shown because it is one of the prayer descriptions named when sadl is discussed. In this text as reported, placing one hand on the other is not mentioned. How scholars use this is for a teacher to explain.
- `man_who_prayed_badly`: Shown because this teaching about prayer is named when sadl is discussed. In this text as reported, placing one hand on the other is not mentioned. How scholars use this is for a teacher to explain.

---

# Ibn Ashir (al-Murshid al-Mu'in): purification and prayer chapters

**Status: framework only. The Arabic text is pending a cleared source.**

Decision (Dec 14, 2026, picked by Chief of Staff for Victorious): show the Arabic matn only (public domain, source credited),
plus a word list that is vocabulary only, with no rulings. Every English explanation slot shows
"awaiting teacher's explanation" until a qualified Maliki teacher writes it. No AI English summaries of fiqh are written.

What is in the app now:

| File | Content |
|---|---|
| `app/src/main/assets/matn/ibn_ashir.json` | The matn file. Empty on purpose: no chapters, no verses, no word list, no source. |
| `app/src/main/java/.../matn/IbnAshirMatn.kt` | Data model (chapters, sections, verses, word list, source) and the fixed texts. |
| `app/src/main/java/.../ui/screens/IbnAshirScreen.kt` | Screens in the Learn tab: chapters, one chapter, word list. |

While the file is empty, the screens show "Arabic text pending a cleared source". Each verse or section has an English
explanation slot that always shows exactly "awaiting teacher's explanation", even if the file holds other text.
The word list has the format Arabic word, transliteration, plain English meaning of the word only, and is marked
"draft, teacher review pending". It has no entries yet. Unit tests check that the file stays empty, that no Arabic
letters are bundled, and that every explanation slot is empty.

## File format (for when a cleared source is added)

```json
{
  "work": "Ibn Ashir (al-Murshid al-Mu'in)",
  "source": { "name": "...", "edition": "...", "license": "...", "url": "..." },
  "chapters": [
    {
      "id": "purification",
      "title": "...",
      "verses": [ { "number": 1, "arabic": "...", "explanation": null } ],
      "sections": [ { "id": "...", "title": "...", "verses": [], "explanation": null } ]
    }
  ],
  "vocabulary": [ { "arabic": "...", "transliteration": "...", "gloss": "...", "chapterId": "purification" } ]
}
```

Leave every `explanation` empty (null). The app does not show it.

## Teacher checklist

Please tick each line and write notes beside anything that is wrong.

**Source and license**
- [ ] The Arabic text comes from a source that is cleared for reuse in a public Apache-2.0 repo, and the edition is named.
- [ ] The source is credited on the Sources screen.

**Arabic matn**
- [ ] The text is the matn of Ibn Ashir itself, not a commentary.
- [ ] Only the purification and prayer chapters are included, and both are complete.
- [ ] Every verse is copied exactly, with the same vowelling, spelling and verse order as the chosen edition.
- [ ] No verse is missing, added, merged or split.
- [ ] Chapter and section headings match the chosen edition.
- [ ] The Arabic shows correctly, right to left, in the Amiri font on a phone.

**English explanations**
- [ ] Every explanation slot still shows "awaiting teacher's explanation" until you write it.
- [ ] No AI-written explanation or summary is shown anywhere.

**Word list**
- [ ] Each entry is only an Arabic word, its transliteration and a plain English meaning of that word.
- [ ] No entry explains a ruling.
- [ ] Transliteration and meanings are correct.
- [ ] The list is marked "draft, teacher review pending" until you approve it.

**Reviewer:** ____________________  **Date:** ____________  **Notes:**
