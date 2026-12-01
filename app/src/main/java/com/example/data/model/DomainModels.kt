package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TargetLanguage(
    val code: String,
    val czechName: String,
    val nativeName: String,
    val flag: String,
    val bcp47Tag: String
) {
    EN("EN", "Angličtina", "English", "🇬🇧", "en-US"),
    DE("DE", "Němčina", "Deutsch", "🇩🇪", "de-DE"),
    ES("ES", "Španělština", "Español", "🇪🇸", "es-ES"),
    FR("FR", "Francouzština", "Français", "🇫🇷", "fr-FR"),
    IT("IT", "Italština", "Italiano", "🇮🇹", "it-IT");

    companion object {
        fun fromCode(code: String?): TargetLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class CefrLevel(
    val code: String,
    val czechTitle: String,
    val nextLevel: String?
) {
    A1("A1", "Úplný začátečník", "A2"),
    A2("A2", "Mírně pokročilý", "B1"),
    B1("B1", "Středně pokročilý", "B2"),
    B2("B2", "Vyšší pokročilý", "C1"),
    C1("C1", "Pokročilý / Plynulý", null);

    companion object {
        fun fromCode(code: String?): CefrLevel =
            entries.firstOrNull { it.code == code } ?: A1
    }
}

enum class StudyEnvironment(
    val code: String,
    val czechTitle: String,
    val subtitle: String,
    val tutorName: String,
    val tutorEntrance: String,
    @DrawableRes val avatarRes: Int?
) {
    MINIMAL(
        code = "MINIMAL",
        czechTitle = "Minimalistický klid",
        subtitle = "Čisté noční studio bez rušivých prvků",
        tutorName = "Koučka Klára",
        tutorEntrance = "Vítej v klidném studiu. Soustřeďme se na čistý projev a přesnou výslovnost.",
        avatarRes = null
    ),
    SCIFI(
        code = "SCIFI",
        czechTitle = "Sci-Fi Vesmír",
        subtitle = "Mimozemšťané, raketoplány a galaktická loď",
        tutorName = "Velitel Zyx-9",
        tutorEntrance = "Příjem z paluby hvězdné lodi Nebula! Mimozemský lingvista Zyx je připraven na přenos.",
        avatarRes = R.drawable.img_tutor_scifi
    ),
    MOTORSPORT(
        code = "MOTORSPORT",
        czechTitle = "Motorsport Garáž",
        subtitle = "Motorky, auta a vůně benzínu",
        tutorName = "Fousatý motorkář Marek",
        tutorEntrance = "Marek právě dorazil v kožené bundě, otočil si židli opěradlem dopředu, sedl si na ni naopak a mrkl na tebe.",
        avatarRes = R.drawable.img_tutor_motorsport
    ),
    KIDS(
        code = "KIDS",
        czechTitle = "Pohádkový svět",
        subtitle = "Hravé bytosti a kouzelný les pro děti",
        tutorName = "Lesní víla Lumi",
        tutorEntrance = "Kouzelná víla Lumi rozvířila zlatý prach mezi světluškami a usmála se na tebe!",
        avatarRes = R.drawable.img_tutor_kids
    ),
    MUSIC(
        code = "MUSIC",
        czechTitle = "Hudba & Rock",
        subtitle = "Koncertní pódium, kytary a rocková energie",
        tutorName = "Rocker Dan",
        tutorEntrance = "Drsný rocker Dan odložil elektrickou kytaru k zesilovači a naladil se na tvůj rytmus!",
        avatarRes = R.drawable.img_tutor_music
    );

    companion object {
        fun fromCode(code: String?): StudyEnvironment =
            entries.firstOrNull { it.code == code } ?: MINIMAL
    }
}

enum class TutorVoiceGender(val code: String, val czechLabel: String) {
    FEMALE("FEMALE", "Ženský hlas"),
    MALE("MALE", "Mužský hlas"),
    NEUTRAL("NEUTRAL", "Neutrální");

    companion object {
        fun fromCode(code: String?): TutorVoiceGender =
            entries.firstOrNull { it.code == code } ?: FEMALE
    }
}

enum class TutorAgeGroup(val code: String, val czechLabel: String) {
    YOUNG("YOUNG", "Mladší (20–30)"),
    ADULT("ADULT", "Dospělý (30–45)"),
    WISE("WISE", "Zkušený (50+)");

    companion object {
        fun fromCode(code: String?): TutorAgeGroup =
            entries.firstOrNull { it.code == code } ?: ADULT
    }
}

enum class LearningMode(val czechTitle: String) {
    FLASHCARDS("Kartičky"),
    QUIZ("Kvíz"),
    LISTENING("Poslech"),
    GRAMMAR("Gramatika"),
    PRONUNCIATION("Výslovnost"),
    DIALOGUE("Dialogy")
}

enum class GrammarTopic(val czechTitle: String) {
    TENSES("Časy a slovesa"),
    ARTICLES("Členy a rody"),
    PREPOSITIONS("Předložky"),
    CONDITIONALS("Podmínkové věty"),
    PHRASALS("Fráze a idiomy")
}

enum class EasterEggType {
    CRACK,
    EXPLOSION,
    MUSHROOM,
    FUNNY_MISTAKE
}

data class EasterEggEvent(
    val type: EasterEggType,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class VocabItem(
    val id: String,
    val languageCode: String,
    val foreignText: String,
    val czech: String,
    val phonetic: String,
    val exampleForeign: String,
    val exampleCs: String,
    val level: CefrLevel,
    val category: String,
    val colloquial: Boolean = false,
    val literalMeaningNote: String = "",
    val customDeck: Boolean = false,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val nextReviewMillis: Long = 0L,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val easterEggTrigger: EasterEggType? = null
)

data class GrammarQuestion(
    val id: String,
    val languageCode: String,
    val level: CefrLevel,
    val topic: GrammarTopic,
    val promptCs: String,
    val sentenceWithBlank: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationCs: String
)

data class DialogueLine(
    val speaker: String,
    val foreignText: String,
    val czechText: String
)

data class DialogueScene(
    val id: String,
    val languageCode: String,
    val level: CefrLevel,
    val titleCs: String,
    val settingCs: String,
    val category: String,
    val lines: List<DialogueLine>,
    val questionCs: String,
    val answerOptions: List<String>,
    val correctAnswerIndex: Int
)

data class LevelReadiness(
    val language: TargetLanguage,
    val currentLevel: CefrLevel,
    val nextLevel: CefrLevel?,
    val overallPercent: Int,
    val missingRequirementsCs: List<String>,
    val examUnlocked: Boolean
)

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val photoUrl: String? = null,
    val activeLanguage: String = "EN",
    val hobbies: List<String> = emptyList(),
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val dailyChallengesCompleted: Long = 0L,
    val selectedEnvironment: String = "MINIMAL",
    val tutorVoiceGender: String = "FEMALE",
    val tutorAgeGroup: String = "ADULT",
    val humorEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val socialShareEnabled: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val lastActiveEpochDay: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LanguageProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "EN",
    val currentLevel: String = "A1",
    val adaptiveDifficulty: Double = 1.0,
    val xp: Long = 0L,
    val wordsMastered: Long = 0L,
    val grammarTenseScore: Long = 20L,
    val grammarArticlesScore: Long = 20L,
    val grammarPrepositionsScore: Long = 20L,
    val grammarConditionalsScore: Long = 15L,
    val grammarPhrasalScore: Long = 20L,
    val vocabScore: Long = 25L,
    val listeningScore: Long = 20L,
    val speakingScore: Long = 20L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VocabProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "EN",
    val foreignText: String = "",
    val czech: String = "",
    val phonetic: String = "",
    val exampleForeign: String = "",
    val exampleCs: String = "",
    val level: String = "A1",
    val category: String = "Každodenní život",
    val colloquial: Boolean = false,
    val customDeck: Boolean = false,
    val repetitions: Long = 0L,
    val intervalDays: Long = 0L,
    val easeFactor: Double = 2.5,
    val nextReviewMillis: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LevelCertificateDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "EN",
    val level: String = "A1",
    val recipientName: String = "",
    val scorePercent: Long = 0L,
    val certificateCode: String = "",
    val issuedDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val activeLanguage: String = "EN",
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val currentLevel: String = "A1",
    val wordsMastered: Long = 0L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
