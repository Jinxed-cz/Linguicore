package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.SoundEffect
import com.example.core.SoundAndSpeechManager
import com.example.data.local.OfflinePackEntity
import com.example.data.model.CefrLevel
import com.example.data.model.EasterEggEvent
import com.example.data.model.EasterEggType
import com.example.data.model.GrammarTopic
import com.example.data.model.LanguageProgressDoc
import com.example.data.model.LeaderboardEntryDoc
import com.example.data.model.LevelCertificateDoc
import com.example.data.model.LevelReadiness
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import com.example.data.model.UserProfileDoc
import com.example.data.model.VocabItem
import com.example.data.remote.AiTutorRepository
import com.example.data.remote.ChatMessage
import com.example.data.remote.LanguageRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiChatState {
    data object Idle : AiChatState
    data class Streaming(val partialText: String) : AiChatState
    data class Error(val message: String) : AiChatState
}

data class DashboardUiModel(
    val profile: UserProfileDoc,
    val activeLanguage: TargetLanguage,
    val activeProgress: LanguageProgressDoc?,
    val allProgress: List<LanguageProgressDoc>,
    val readiness: LevelReadiness,
    val vocabDeck: List<VocabItem>,
    val offlinePacks: List<OfflinePackEntity>,
    val certificates: List<LevelCertificateDoc>,
    val leaderboard: List<LeaderboardEntryDoc>
)

class MainViewModel(
    private val repo: LanguageRepository,
    private val aiRepo: AiTutorRepository,
    val speechManager: SoundAndSpeechManager,
    private val currentUserId: String
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _activeEasterEgg = MutableStateFlow<EasterEggEvent?>(null)
    val activeEasterEgg: StateFlow<EasterEggEvent?> = _activeEasterEgg.asStateFlow()

    private val _showAbsenceRefresher = MutableStateFlow(false)
    val showAbsenceRefresher: StateFlow<Boolean> = _showAbsenceRefresher.asStateFlow()
    private var absenceChecked = false

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _aiChatState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiChatState: StateFlow<AiChatState> = _aiChatState.asStateFlow()

    private val _lastIssuedCertificate = MutableStateFlow<LevelCertificateDoc?>(null)
    val lastIssuedCertificate: StateFlow<LevelCertificateDoc?> = _lastIssuedCertificate.asStateFlow()

    private val profileFlow = repo.observeUserProfile(currentUserId)
    private val langProgressFlow = repo.observeLanguageProgress(currentUserId)
    private val vocabProgressFlow = repo.observeVocabProgress(currentUserId)
    private val certsFlow = repo.observeCertificates(currentUserId)
    private val leaderboardFlow = repo.observeLeaderboard(currentUserId)
    private val offlinePacksFlow = repo.observeOfflinePacks()

    // Combine core flows safely with two-tier CancellationException unwrapping
    val dashboardState: StateFlow<UiState<DashboardUiModel>> = combine(
        profileFlow,
        langProgressFlow,
        vocabProgressFlow,
        certsFlow,
        leaderboardFlow
    ) { profile, langList, vocabDocs, certs, lb ->
        val effectiveProfile = profile ?: UserProfileDoc(userId = currentUserId)
        val activeLang = TargetLanguage.fromCode(effectiveProfile.activeLanguage)
        val activeProg = langList.firstOrNull { it.languageCode == activeLang.code }
        val readiness = repo.calculateReadiness(activeLang, activeProg)
        val mergedVocab = repo.mergeVocabulary(
            language = activeLang,
            cloudProgress = vocabDocs,
            offlineCache = emptyList(),
            hobbies = effectiveProfile.hobbies
        )
        DashboardUiModel(
            profile = effectiveProfile,
            activeLanguage = activeLang,
            activeProgress = activeProg,
            allProgress = langList,
            readiness = readiness,
            vocabDeck = mergedVocab,
            offlinePacks = emptyList(),
            certificates = certs,
            leaderboard = lb
        )
    }.combine(offlinePacksFlow) { model, packs ->
        model.copy(offlinePacks = packs)
    }.map<DashboardUiModel, UiState<DashboardUiModel>> { model ->
        if (!absenceChecked && model.profile.lastActiveEpochDay > 0L) {
            absenceChecked = true
            val today = System.currentTimeMillis() / 86_400_000L
            if (today - model.profile.lastActiveEpochDay >= 2L) {
                _showAbsenceRefresher.value = true
            }
            viewModelScope.launch {
                repo.markActiveToday(model.profile.streakDays, model.profile.lastActiveEpochDay)
            }
        }
        UiState.Success(model)
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.e(TAG, "Dashboard stream error", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Nepodařilo se načíst studijní data."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    init {
        viewModelScope.launch {
            val res = repo.ensureUserInitialized()
            res.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Synchronizace profilu se nezdařila."
            }
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun dismissAbsenceRefresher() {
        _showAbsenceRefresher.value = false
    }

    fun dismissEasterEgg() {
        _activeEasterEgg.value = null
    }

    fun clearIssuedCertificate() {
        _lastIssuedCertificate.value = null
    }

    fun switchLanguage(language: TargetLanguage) {
        viewModelScope.launch {
            repo.updateProfileFields(mapOf("activeLanguage" to language.code))
                .onFailure { _statusBanner.value = it.localizedMessage }
            _chatMessages.value = emptyList()
        }
    }

    fun switchEnvironment(env: StudyEnvironment) {
        viewModelScope.launch {
            repo.updateProfileFields(mapOf("selectedEnvironment" to env.code))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateTutorPersona(gender: TutorVoiceGender, age: TutorAgeGroup) {
        viewModelScope.launch {
            repo.updateProfileFields(
                mapOf(
                    "tutorVoiceGender" to gender.code,
                    "tutorAgeGroup" to age.code
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateSettingsToggle(field: String, value: Boolean) {
        viewModelScope.launch {
            repo.updateProfileFields(mapOf(field to value))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun saveHobbiesOnboarding(hobbies: List<String>) {
        viewModelScope.launch {
            repo.updateProfileFields(
                mapOf(
                    "hobbies" to hobbies.take(12),
                    "onboardingCompleted" to true
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun reviewVocabCard(item: VocabItem, quality: Int, model: DashboardUiModel) {
        val isCorrect = quality >= 3
        val soundOn = model.profile.soundEffectsEnabled
        val humorOn = model.profile.humorEnabled

        if (isCorrect) {
            speechManager.playEffect(SoundEffect.SUCCESS, soundOn)
            if (humorOn && item.easterEggTrigger != null) {
                triggerEasterEgg(item.easterEggTrigger, item.languageCode, soundOn)
            }
        } else {
            speechManager.playEffect(SoundEffect.ERROR_BOING, soundOn)
            if (humorOn) {
                triggerFunnyMistake(item.languageCode)
            }
        }

        viewModelScope.launch {
            repo.recordCardReview(
                item = item,
                quality = quality,
                currentProgress = model.activeProgress,
                globalXp = model.profile.xp,
                globalStreak = model.profile.streakDays
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun submitPracticeAnswer(
        topic: GrammarTopic?,
        listeningDelta: Long = 0L,
        speakingDelta: Long = 0L,
        isCorrect: Boolean,
        isDailyChallenge: Boolean = false,
        easterEggOnSuccess: EasterEggType? = null,
        model: DashboardUiModel
    ) {
        val soundOn = model.profile.soundEffectsEnabled
        val humorOn = model.profile.humorEnabled

        if (isCorrect) {
            speechManager.playEffect(SoundEffect.SUCCESS, soundOn)
            if (humorOn && easterEggOnSuccess != null) {
                triggerEasterEgg(easterEggOnSuccess, model.activeLanguage.code, soundOn)
            }
        } else {
            speechManager.playEffect(SoundEffect.ERROR_BOING, soundOn)
            if (humorOn) {
                triggerFunnyMistake(model.activeLanguage.code)
            }
        }

        viewModelScope.launch {
            repo.recordSkillPractice(
                languageCode = model.activeLanguage.code,
                topic = topic,
                listeningDelta = listeningDelta,
                speakingDelta = speakingDelta,
                isCorrect = isCorrect,
                isDailyChallenge = isDailyChallenge,
                currentProgress = model.activeProgress,
                globalXp = model.profile.xp
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun triggerEasterEgg(type: EasterEggType, langCode: String, soundOn: Boolean) {
        val comment = when (type) {
            EasterEggType.CRACK -> when (langCode) {
                "DE" -> "Oops! Ein kleiner Riss im Display – aber dein Kopf bleibt heil!"
                "ES" -> "¡Ups! ¡Una grieta en la pantalla! Menos mal que es de broma."
                "FR" -> "Aïe ! Une fissure sur l'écran ! Heureusement c'est virtuel."
                "IT" -> "Ops! Una crepa sullo schermo! Meno male che è uno scherzo."
                else -> "Whoa! Looks like you cracked that word—and the screen!"
            }
            EasterEggType.EXPLOSION -> when (langCode) {
                "DE" -> "KABUMM! Dein Wortschatz ist gerade explodiert!"
                "ES" -> "¡BUM! ¡Tu vocabulario acaba de explotar de energía!"
                "FR" -> "BOUM ! Ton vocabulaire vient d'exploser !"
                "IT" -> "BOOM! Il tuo vocabolario è appena esploso!"
                else -> "KABOOM! Mind blown—that translation was pure dynamite!"
            }
            EasterEggType.MUSHROOM -> when (langCode) {
                "DE" -> "Plopp! Frische Pilze direkt aus dem Wald!"
                "ES" -> "¡Boing! ¡Setas frescas saltando por la pantalla!"
                "FR" -> "Pop ! Des champignons tout frais qui sautent !"
                "IT" -> "Pop! Funghi freschi direttamente sullo schermo!"
                else -> "Boing! Fresh mushrooms popping up—keep growing your skills!"
            }
            EasterEggType.FUNNY_MISTAKE -> ""
        }
        when (type) {
            EasterEggType.CRACK -> speechManager.playEffect(SoundEffect.CRACK, soundOn)
            EasterEggType.EXPLOSION -> speechManager.playEffect(SoundEffect.EXPLOSION, soundOn)
            EasterEggType.MUSHROOM -> speechManager.playEffect(SoundEffect.MUSHROOM_POP, soundOn)
            EasterEggType.FUNNY_MISTAKE -> {}
        }
        _activeEasterEgg.value = EasterEggEvent(type = type, comment = comment)
    }

    private fun triggerFunnyMistake(langCode: String) {
        val quips = when (langCode) {
            "DE" -> listOf(
                "Hoppla! Nicht ganz, aber selbst Goethe musste mal raten!",
                "Autsch! Das Wort hat sich kurz versteckt – versuch's nochmal!"
            )
            "ES" -> listOf(
                "¡Ay caramba! Casi lo tienes, ¡inténtalo otra vez!",
                "¡Ups! Esa palabra se fue de siesta."
            )
            "FR" -> listOf(
                "Ouh là là ! Pas tout à fait, mais c'est en forgeant qu'on devient forgeron !",
                "Zut alors ! Le mot s'est échappé, rattrape-le !"
            )
            "IT" -> listOf(
                "Mamma mia! Ci sei quasi, riprova con calma!",
                "Ops! Questa parola è scappata a prendere un espresso."
            )
            else -> listOf(
                "Whoops! Close—even Shakespeare had typos on Mondays!",
                "Plot twist! That wasn't it, give it another shot!"
            )
        }
        _activeEasterEgg.value = EasterEggEvent(
            type = EasterEggType.FUNNY_MISTAKE,
            comment = quips.random()
        )
    }

    fun importCustomList(rawText: String, model: DashboardUiModel) {
        viewModelScope.launch {
            val level = CefrLevel.fromCode(model.activeProgress?.currentLevel)
            repo.importCustomVocabList(model.activeLanguage.code, level, rawText)
                .onSuccess { count ->
                    _statusBanner.value = if (count > 0) {
                        "Importováno $count vlastních slovíček (${model.activeLanguage.czechName})."
                    } else {
                        "Nebyla nalezena žádná platná položka. Použij formát: slovo ; překlad"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun downloadOfflinePack(language: TargetLanguage, level: CefrLevel) {
        viewModelScope.launch {
            repo.downloadOfflinePack(language, level)
                .onSuccess { count ->
                    _statusBanner.value = "Balíček ${language.code} ${level.code} ($count položek) uložen pro offline režim."
                }
                .onFailure { _statusBanner.value = "Stažení offline balíčku selhalo." }
        }
    }

    fun removeOfflinePack(pack: OfflinePackEntity) {
        viewModelScope.launch {
            repo.removeOfflinePack(pack)
            _statusBanner.value = "Offline balíček ${pack.titleCs} byl odebrán."
        }
    }

    fun completeLevelExam(scorePercent: Int, model: DashboardUiModel) {
        val currentLevel = CefrLevel.fromCode(model.activeProgress?.currentLevel)
        viewModelScope.launch {
            repo.completeLevelExamAndIssueCertificate(
                language = model.activeLanguage,
                completedLevel = currentLevel,
                scorePercent = scorePercent,
                recipientName = model.profile.displayName
            ).onSuccess { cert ->
                speechManager.playEffect(SoundEffect.LEVEL_UP, model.profile.soundEffectsEnabled)
                _lastIssuedCertificate.value = cert
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Vystavení certifikátu selhalo."
            }
        }
    }

    fun sendAiTutorMessage(
        text: String,
        model: DashboardUiModel,
        speakReply: Boolean = true
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = trimmed
        )
        val historyBefore = _chatMessages.value
        _chatMessages.value = historyBefore + userMsg

        val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
        val gender = TutorVoiceGender.fromCode(model.profile.tutorVoiceGender)
        val age = TutorAgeGroup.fromCode(model.profile.tutorAgeGroup)
        val level = CefrLevel.fromCode(model.activeProgress?.currentLevel)
        val diff = model.activeProgress?.adaptiveDifficulty ?: 1.0

        viewModelScope.launch {
            _aiChatState.value = AiChatState.Streaming("")
            var finalReply = ""
            try {
                aiRepo.streamTutorReply(
                    userMessage = trimmed,
                    history = historyBefore,
                    language = model.activeLanguage,
                    level = level,
                    environment = env,
                    voiceGender = gender,
                    ageGroup = age,
                    hobbies = model.profile.hobbies,
                    humorEnabled = model.profile.humorEnabled,
                    adaptiveDifficulty = diff
                ).collect { partial ->
                    finalReply = partial
                    _aiChatState.value = AiChatState.Streaming(partial)
                }

                val tutorMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    fromUser = false,
                    text = finalReply
                )
                _chatMessages.value = _chatMessages.value + tutorMsg
                _aiChatState.value = AiChatState.Idle

                if (speakReply && finalReply.isNotBlank()) {
                    val spokenPart = finalReply.substringBefore("[Tip CZ:").trim()
                    speechManager.speak(
                        text = spokenPart,
                        language = model.activeLanguage,
                        voiceGender = gender,
                        ageGroup = age
                    )
                }

                // Reward speaking/conversation XP
                repo.recordSkillPractice(
                    languageCode = model.activeLanguage.code,
                    topic = null,
                    speakingDelta = 4L,
                    isCorrect = true,
                    currentProgress = model.activeProgress,
                    globalXp = model.profile.xp
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timeout", e)
                _aiChatState.value = AiChatState.Error("AI tutor neodpověděl včas (timeout 60s). Zkus to znovu.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor error", e)
                _aiChatState.value = AiChatState.Error(e.localizedMessage ?: "AI konverzace selhala.")
            }
        }
    }

    private companion object {
        const val TAG = "MainVM"
    }
}
