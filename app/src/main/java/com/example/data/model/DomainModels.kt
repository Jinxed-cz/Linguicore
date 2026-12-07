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
    val standardSummaryCs: String,
    val nextLevel: String?,
    val realWorldExamCs: String,
    val targetVocabEstimate: Int,
    val canDoCs: String
) {
    A1(
        code = "A1",
        czechTitle = "Úplný začátečník",
        standardSummaryCs = "Základní slovní zásoba, představení se, přítomný čas a jednoduché fráze.",
        nextLevel = "A2",
        realWorldExamCs = "Cambridge Starters/Movers • Goethe A1 • DELE A1 • DELF A1 • CILS A1",
        targetVocabEstimate = 350,
        canDoCs = "Rozumí známým každodenním slovům, představí se a zeptá se na základní informace."
    ),
    A2(
        code = "A2",
        czechTitle = "Mírně pokročilý",
        standardSummaryCs = "Běžné situace (cestování, kavárna, práce), minulý čas prostý a předpřítomný čas.",
        nextLevel = "B1",
        realWorldExamCs = "Cambridge A2 Key (KET) • Goethe A2 • DELE A2 • DELF A2 • CILS A2",
        targetVocabEstimate = 850,
        canDoCs = "Domluví se v běžných situacích, popíše minulé události, rodinu a bezprostřední okolí."
    ),
    B1(
        code = "B1",
        czechTitle = "Středně pokročilý",
        standardSummaryCs = "Souvislé vyjadřování názorů, předložkové vazby, trpný rod a pracovní situace.",
        nextLevel = "B2",
        realWorldExamCs = "Cambridge B1 Preliminary (PET) • Goethe B1 • DELE B1 • DELF B1 • CILS B1",
        targetVocabEstimate = 1800,
        canDoCs = "Samostatně řeší situace na cestách i v práci, umí vysvětlit své názory, důvody a plány."
    ),
    B2(
        code = "B2",
        czechTitle = "Vyšší pokročilý",
        standardSummaryCs = "Plynulá debata, 2. a 3. kondicionál, nepřímá řeč a předminulý čas (Past Perfect).",
        nextLevel = "C1",
        realWorldExamCs = "Cambridge B2 First (FCE) • Goethe B2 • DELE B2 • DELF B2 • CILS B2",
        targetVocabEstimate = 3500,
        canDoCs = "Plynule diskutuje s rodilými mluvčími, obhájí stanovisko a zvládne složitější texty."
    ),
    C1(
        code = "C1",
        czechTitle = "Pokročilý / Plynulý",
        standardSummaryCs = "Inverze, subjunktiv, idiomatické obraty, akademický a profesní registr.",
        nextLevel = "C2",
        realWorldExamCs = "Cambridge C1 Advanced (CAE) • Goethe C1 • DELE C1 • DALF C1 • CILS C1",
        targetVocabEstimate = 6500,
        canDoCs = "Vyjadřuje se pohotově a bez hledání slov v pracovním, akademickém i společenském kontextu."
    ),
    C2(
        code = "C2",
        czechTitle = "Rodilý mluvčí / Mistrovství",
        standardSummaryCs = "Jemné stylistické odstíny, ironie, rétorika, smíšené podmínky a přirozené idiomy.",
        nextLevel = null,
        realWorldExamCs = "Cambridge C2 Proficiency (CPE) • Goethe C2 GDS • DELE C2 • DALF C2 • CILS C2",
        targetVocabEstimate = 10000,
        canDoCs = "Bez námahy rozumí téměř všemu slyšenému i čtenému a vyjadřuje se s přesností rodilého mluvčího."
    );

    companion object {
        fun fromCode(code: String?): CefrLevel =
            entries.firstOrNull { it.code == code } ?: A1
    }
}

enum class TeachingStyle(
    val code: String,
    val czechTitle: String,
    val subtitleCs: String
) {
    STRUCTURAL(
        code = "STRUCTURAL",
        czechTitle = "Logický vzorec",
        subtitleCs = "Přehledná struktura věty, koncovek a jasné pravidlo"
    ),
    ANALOGY_CZ(
        code = "ANALOGY_CZ",
        czechTitle = "Přirovnání k češtině",
        subtitleCs = "Lidské vysvětlení bez pouček přes českou intuici"
    ),
    CONTEXT_DRILL(
        code = "CONTEXT_DRILL",
        czechTitle = "Věty ze života",
        subtitleCs = "Srovnání krátkých reálných situací vedle sebe"
    );

    companion object {
        fun fromCode(code: String?): TeachingStyle =
            entries.firstOrNull { it.code == code } ?: STRUCTURAL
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

enum class TutorVoiceStyle(val code: String, val czechLabel: String, val descriptionCs: String) {
    NATURAL("NATURAL", "Přirozený rozhovor", "Čistý, klidný a přirozený mluvený projev"),
    STORYTELLER_LISKA("STORYTELLER_LISKA", "Vypravěč (styl Pavel Liška)", "Uvolněný, hravý, lehce poetický a vřelý přednes");

    companion object {
        fun fromCode(code: String?): TutorVoiceStyle =
            entries.firstOrNull { it.code == code } ?: NATURAL
    }
}

enum class StudyEnvironment(
    val code: String,
    val czechTitle: String,
    val subtitle: String,
    val tutorName: String,
    val shortName: String,
    val defaultGender: TutorVoiceGender,
    val defaultAge: TutorAgeGroup,
    val geminiVoiceMale: String,
    val geminiVoiceFemale: String,
    val tutorEntrance: String,
    @DrawableRes val avatarRes: Int?
) {
    MINIMAL(
        code = "MINIMAL",
        czechTitle = "Klára",
        subtitle = "Klidný konverzační styl",
        tutorName = "Klára",
        shortName = "Klára",
        defaultGender = TutorVoiceGender.FEMALE,
        defaultAge = TutorAgeGroup.YOUNG,
        geminiVoiceMale = "Umbriel",
        geminiVoiceFemale = "Sulafat",
        tutorEntrance = "Klára se klidně usmála do kamery a přivítala tě.",
        avatarRes = R.drawable.img_face_minimal_1796584349183
    ),
    SCIFI(
        code = "SCIFI",
        czechTitle = "Zyx-9",
        subtitle = "Sci-Fi styl",
        tutorName = "Zyx-9",
        shortName = "Zyx-9",
        defaultGender = TutorVoiceGender.FEMALE,
        defaultAge = TutorAgeGroup.YOUNG,
        geminiVoiceMale = "Rasalgethi",
        geminiVoiceFemale = "Erinome",
        tutorEntrance = "Zyx-9 navázala živé spojení z můstku lodi.",
        avatarRes = R.drawable.img_face_scifi_1796584351938
    ),
    MOTORSPORT(
        code = "MOTORSPORT",
        czechTitle = "Marek",
        subtitle = "Uvolněný kamarádský styl",
        tutorName = "Marek",
        shortName = "Marek",
        defaultGender = TutorVoiceGender.MALE,
        defaultAge = TutorAgeGroup.YOUNG,
        geminiVoiceMale = "Zubenelgenubi",
        geminiVoiceFemale = "Kore",
        tutorEntrance = "Marek se opřel o ponk v dílně a přátelsky na tebe kývl.",
        avatarRes = R.drawable.img_face_motorsport_1796584350347
    ),
    KIDS(
        code = "KIDS",
        czechTitle = "Lumi",
        subtitle = "Hravý pohádkový styl",
        tutorName = "Lumi",
        shortName = "Lumi",
        defaultGender = TutorVoiceGender.FEMALE,
        defaultAge = TutorAgeGroup.YOUNG,
        geminiVoiceMale = "Puck",
        geminiVoiceFemale = "Leda",
        tutorEntrance = "Lumi se usmála v prosluněném lese.",
        avatarRes = R.drawable.img_face_kids_1796584350568
    ),
    MUSIC(
        code = "MUSIC",
        czechTitle = "Dan",
        subtitle = "Hudební pohoda",
        tutorName = "Dan",
        shortName = "Dan",
        defaultGender = TutorVoiceGender.MALE,
        defaultAge = TutorAgeGroup.YOUNG,
        geminiVoiceMale = "Fenrir",
        geminiVoiceFemale = "Zephyr",
        tutorEntrance = "Dan odložil kytaru a naladil se na tvůj rytmus.",
        avatarRes = R.drawable.img_face_music_1796584351896
    );

    companion object {
        fun fromCode(code: String?): StudyEnvironment =
            entries.firstOrNull { it.code == code } ?: MINIMAL
    }
}

enum class LearningMode(val czechTitle: String, val shortHelpCs: String) {
    GUIDED("Stezka A1–C2", "Krok za krokem od nuly k rodilému mluvčímu: slovíčka, spojovačka a věty"),
    FLASHCARDS("Kartičky", "Chytré opakování slovíček se zvukem a tvary"),
    QUIZ("Kvíz", "Rychlý výběr správného překladu a významu"),
    LISTENING("Poslech", "Poznej slovíčko podle přirozeného mluveného slova"),
    GRAMMAR("Gramatika", "Výklad časů, členů a vazeb od A1 až po C2"),
    PRONUNCIATION("Výslovnost", "Přesná kontrola tvé mluvené výslovnosti"),
    DIALOGUE("Dialogy", "Reálné dospělé rozhovory od kavárny po pracovní vyjednávání")
}

enum class GrammarTopic(val czechTitle: String) {
    TENSES("Časy a slovesa"),
    ARTICLES("Členy a rody"),
    PREPOSITIONS("Předložky"),
    CONDITIONALS("Podmínkové věty"),
    PHRASALS("Fráze a idiomy")
}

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
    val grammarForms: List<String> = emptyList(),
    val lessonOrder: Int = 1,
    val grammarNoteCs: String = ""
)

data class LessonSentence(
    val foreignText: String,
    val czechText: String,
    val grammarTipCs: String
)

data class LessonUnit(
    val id: String,
    val languageCode: String,
    val lessonNumber: Int,
    val level: CefrLevel,
    val titleCs: String,
    val subtitleCs: String,
    val grammarRuleTitleCs: String,
    val grammarRuleExplanationCs: String,
    val altExplanationAnalogyCs: String = "",
    val altExplanationContextCs: String = "",
    val wordsOnly: Boolean,
    val vocabIds: List<String>,
    val practiceSentences: List<LessonSentence> = emptyList()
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

data class DailyProgressPoint(
    val epochDay: Long,
    val dateLabel: String,
    val xpEarned: Int,
    val overallPercent: Int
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
    val tutorAgeGroup: String = "YOUNG",
    val humorEnabled: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val socialShareEnabled: Boolean = false,
    val darkModeEnabled: Boolean = false,
    val onboardingCompleted: Boolean = true,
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
    val grammarTenseScore: Long = 0L,
    val grammarArticlesScore: Long = 0L,
    val grammarPrepositionsScore: Long = 0L,
    val grammarConditionalsScore: Long = 0L,
    val grammarPhrasalScore: Long = 0L,
    val vocabScore: Long = 0L,
    val listeningScore: Long = 0L,
    val speakingScore: Long = 0L,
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
