package com.victorious.akbaracademy.learn

data class StudyPassageRef(val surah: Int, val first: Int, val last: Int = first)

object PrayerStudy {
    val chapters = mapOf(
        "foundation" to ("10.1" to "The form of prayer"),
        "fajr" to ("10.1e" to "Subh and recitation • see also §10.2 for qunut"),
        "dhuhr" to ("10.5" to "Dhuhr • recitation, sitting and standing"),
        "asr" to ("10.6b" to "Asr • recitation"),
        "maghrib" to ("10.7" to "Maghrib • recitation and further details"),
        "isha" to ("10.8" to "Isha • recitation"),
    )
    val sections = mapOf("intention" to "10.1b", "opening" to "10.1a–c", "standing" to "10.1d–j",
        "bowing" to "10.1k", "rising" to "10.1m", "prostration" to "10.1n–r",
        "sitting" to "10.3a–b, 10.3i", "ending" to "10.3e–h", "qunut" to "10.2",
        "congregation" to "10.3g–h")
    val passages = mapOf(
        "prep" to listOf(StudyPassageRef(5, 6), StudyPassageRef(2, 144)),
        "standing" to listOf(StudyPassageRef(1, 1, 7), StudyPassageRef(112, 1, 4)),
        "bowing" to listOf(StudyPassageRef(22, 77)),
        "prostration" to listOf(StudyPassageRef(96, 19)),
    )
    val reports = mapOf("opening" to listOf("man_who_prayed_badly"), "bowing" to listOf("abu_humayd"),
        "rising" to listOf("man_who_prayed_badly"), "prostration" to listOf("man_who_prayed_badly"),
        "sitting" to listOf("abu_humayd"))
    val questions = mapOf(
        "prep" to "How can I check purification, clothing, prayer time and direction before I begin?",
        "intention" to "How do I form the intention for this particular prayer?",
        "opening" to "Can you demonstrate the opening takbir and hand position?",
        "standing" to "Which passages do I recite in each cycle, and when do I recite aloud?",
        "bowing" to "Can you show me the position of my back and hands and explain what to say?",
        "rising" to "What do I say as I rise and how do I know when to pause?",
        "prostration" to "Can you demonstrate the two prostrations and the sitting between them?",
        "sitting" to "When do I sit in this prayer, and how do I recite the tashahhud?",
        "ending" to "How do I finish when praying alone or following an imam?",
        "sadl" to "How do Maliki teachers explain the different hand positions?",
        "qunut" to "How is qunut taught in Subh, and which words should I learn?",
        "mistakes" to "What should I do if I lose count or forget part of the prayer?",
        "accessibility" to "How can I adapt my posture if standing or kneeling is difficult?",
        "congregation" to "How do I follow the imam if I join after the prayer begins?",
    )
}
