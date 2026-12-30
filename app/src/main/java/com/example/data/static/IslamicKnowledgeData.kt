package com.example.data.static

import com.example.data.model.KnowledgeArticle

object IslamicKnowledgeData {
    val ARTICLES: List<KnowledgeArticle> = listOf(
        KnowledgeArticle(
            id = "five_pillars",
            category = "Foundations",
            title = "The Five Pillars of Islam",
            summary = "The core acts of worship that form the framework of a Muslim's spiritual life.",
            sections = listOf(
                "1. Shahadah (Declaration of Faith)" to "Bearing witness that there is no deity worthy of worship except Allah, and that Muhammad (peace be upon him) is His Messenger.",
                "2. Salah (Daily Prayer)" to "Performing the five obligatory daily prayers — Fajr, Dhuhr, Asr, Maghrib, and Isha — establishing a direct bond with Allah throughout the day.",
                "3. Zakat (Obligatory Charity)" to "Giving 2.5% of qualifying annual wealth to those in need, purifying both wealth and heart.",
                "4. Sawm (Fasting in Ramadan)" to "Abstaining from food, drink, and wrongdoing from dawn until sunset during the blessed month of Ramadan.",
                "5. Hajj (Pilgrimage to Makkah)" to "Making the sacred pilgrimage to the Kaaba in Makkah at least once in a lifetime for those who are physically and financially able.",
            ),
        ),
        KnowledgeArticle(
            id = "six_articles",
            category = "Aqeedah",
            title = "Six Articles of Faith (Iman)",
            summary = "The essential beliefs every Muslim holds in their heart.",
            sections = listOf(
                "Belief in Allah" to "Recognizing the absolute Oneness (Tawheed) of Allah as Creator, Sustainer, and Sovereign.",
                "Belief in Angels" to "Angels are honored creations of light who obey Allah completely, including Jibreel who conveyed revelation.",
                "Belief in Divine Books" to "Including the Torah, Psalms, Gospel, and the final preserved revelation, the Holy Quran.",
                "Belief in Prophets & Messengers" to "From Adam through Nuh, Ibrahim, Musa, and Isa, concluding with Prophet Muhammad (peace be upon them all).",
                "Belief in the Day of Judgment" to "Accountability for all deeds and eternal justice in the Hereafter.",
                "Belief in Divine Decree (Qadr)" to "Trusting in Allah's perfect knowledge, wisdom, and justice in all matters.",
            ),
        ),
        KnowledgeArticle(
            id = "wudu_guide",
            category = "Worship",
            title = "Step-by-Step Wudu (Ablution)",
            summary = "The Prophetic manner of ritual purification before performing Salah.",
            sections = listOf(
                "Intention & Bismillah" to "Begin with a sincere intention (Niyyah) in the heart and say 'Bismillah'.",
                "Hands & Mouth" to "Wash both hands up to the wrists 3 times, rinse the mouth 3 times, and gently clean the nose 3 times.",
                "Face & Arms" to "Wash the entire face 3 times. Then wash the right arm up to and including the elbow 3 times, followed by the left arm 3 times.",
                "Head & Ears" to "Wipe wet hands gently over the head once (front to back and back to front) and wipe the inside and back of both ears once.",
                "Feet" to "Wash the right foot up to and including the ankles 3 times, followed by the left foot 3 times.",
                "Closing Dua" to "Recite: 'Ash-hadu alla ilaha illallahu wahdahu la sharika lah, wa ash-hadu anna Muhammadan abduhu wa rasuluh.'",
            ),
        ),
        KnowledgeArticle(
            id = "salah_guide",
            category = "Worship",
            title = "Overview of the Five Daily Prayers",
            summary = "Rak'ah counts for Sunnah and Fard prayers throughout the day.",
            sections = listOf(
                "Fajr (Dawn)" to "2 Sunnah (Mu'akkadah) • 2 Fard.",
                "Dhuhr (Midday)" to "4 Sunnah • 4 Fard • 2 Sunnah.",
                "Asr (Afternoon)" to "4 Sunnah (optional) • 4 Fard.",
                "Maghrib (Sunset)" to "3 Fard • 2 Sunnah.",
                "Isha (Night)" to "4 Fard • 2 Sunnah • 3 Witr.",
                "Jumu'ah (Friday)" to "Congregational prayer replacing Dhuhr: Khutbah followed by 2 Fard Rak'ahs.",
            ),
        ),
        KnowledgeArticle(
            id = "quran_etiquette",
            category = "Quran",
            title = "Etiquettes of Reading the Quran",
            summary = "Honoring the Book of Allah through presence of heart and reflection.",
            sections = listOf(
                "Purification & Direction" to "Be in a state of Wudu whenever possible and sit respectfully, preferably facing the Qibla.",
                "Seeking Refuge" to "Begin with Ta'awwudh ('A'udhu billahi minash-shaytanir-rajim') and Bismillah.",
                "Slow, Measured Recitation" to "Recite clearly with Tartil and contemplate the meaning of the verses.",
                "Consistency Over Volume" to "Even a few verses recited every day with sincerity bring immense blessing and peace.",
            ),
        ),
        KnowledgeArticle(
            id = "ramadan_guide",
            category = "Ramadan",
            title = "Ramadan, Fasting & Laylat al-Qadr",
            summary = "Making the most of the holiest month of the Islamic year.",
            sections = listOf(
                "Sehri (Suhoor)" to "A blessed pre-dawn meal before Fajr begins. Even a sip of water carries reward.",
                "Iftar" to "Break the fast promptly at Maghrib sunset with dates and water, saying the prophetic dua.",
                "Laylat al-Qadr" to "Better than a thousand months — seek it in the odd nights of the last ten days of Ramadan (21st, 23rd, 25th, 27th, 29th).",
                "Zakat al-Fitr" to "A charitable gift given before the Eid al-Fitr prayer so everyone can share in the joy of Eid.",
            ),
        ),
    )
}
