package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.LessonCheckpoint
import com.example.core.LocalPrefsManager
import com.example.core.SoundAndSpeechManager
import com.example.core.SoundEffect
import com.example.data.local.OfflinePackEntity
import com.example.data.local.UnitMasteryEntity
import com.example.data.model.CefrLevel
import com.example.data.model.DailyProgressPoint
import com.example.data.model.GrammarTopic
import com.example.data.model.LanguageProgressDoc
import com.example.data.model.LeaderboardEntryDoc
import com.example.data.model.LessonUnit
import com.example.data.model.LevelReadiness
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TeachingStyle
import com.example.data.model.TutorAgeGroup
import com.example.data.model.UserProfileDoc
import com.example.data.model.VocabItem
import com.example.data.remote.AiTutorRepository
import com.example.data.remote.ChatMessage
import com.example.data.remote.LanguageRepository
import com.example.data.remote.parseTutorReply
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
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
    val leaderboard: List<LeaderboardEntryDoc>,
    val dailyTrend: List<DailyProgressPoint>,
    val unitMastery: List<UnitMasteryEntity> = emptyList(),
    val isLocalMode: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repo: LanguageRepository,
    private val aiRepo: AiTutorRepository,
    val speechManager: SoundAndSpeechManager,
    private val currentUserId: String
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _showAbsenceRefresher = MutableStateFlow(false)
    val showAbsenceRefresher: StateFlow<Boolean> = _showAbsenceRefresher.asStateFlow()
    private var absenceChecked = false

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _aiChatState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiChatState: StateFlow<AiChatState> = _aiChatState.asStateFlow()

    private val _adaptiveExplainState = MutableStateFlow<UiState<String>?>(null)
    val adaptiveExplainState: StateFlow<UiState<String>?> = _adaptiveExplainState.asStateFlow()

    private val _activeSpokenMessageId = MutableStateFlow<String?>(null)
    val activeSpokenMessageId: StateFlow<String?> = _activeSpokenMessageId.asStateFlow()

    val completedPlacements: StateFlow<Set<String>> = LocalPrefsManager.completedPlacements
    val lessonCheckpoints: StateFlow<Map<String, LessonCheckpoint>> = LocalPrefsManager.lessonCheckpoints
    val teachingStyle: StateFlow<TeachingStyle> = LocalPrefsManager.teachingStyle
    val userGeminiApiKey: StateFlow<String> = LocalPrefsManager.userGeminiApiKey
    val dailyAiUsage: StateFlow<com.example.core.DailyAiUsage> = LocalPrefsManager.dailyAiUsage
    val hasSeenAiModeIntro: StateFlow<Boolean> = LocalPrefsManager.hasSeenAiModeIntro

    fun markAiModeIntroSeen(context: Context) {
        LocalPrefsManager.markAiModeIntroSeen(context)
    }

    fun refreshDailyAiUsageIfNewDay() {
        LocalPrefsManager.refreshDailyAiUsageIfNewDay()
    }

    private val _apiKeyVerifyState = MutableStateFlow<UiState<String>?>(null)
    val apiKeyVerifyState: StateFlow<UiState<String>?> = _apiKeyVerifyState.asStateFlow()

    private val _optimisticEnv = MutableStateFlow<String?>(null)
    private val _optimisticLang = MutableStateFlow<String?>(null)
    private val _optimisticDarkMode = MutableStateFlow<Boolean?>(null)
    private var activeAiJob: Job? = null
    private var activeExplainJob: Job? = null
    private var chatLoadedForLang: String? = null

    private data class UiOverrides(
        val envCode: String?,
        val langCode: String?,
        val darkMode: Boolean?
    )

    private val profileFlow = repo.observeUserProfile(currentUserId)
    private val langProgressFlow = repo.observeLanguageProgress(currentUserId)
    private val vocabProgressFlow = repo.observeVocabProgress(currentUserId)
    private val leaderboardFlow = repo.observeLeaderboard(currentUserId)
    private val offlinePacksFlow = repo.observeOfflinePacks()

    private val activeLangCodeFlow = combine(profileFlow, _optimisticLang) { prof, optLang ->
        optLang ?: prof?.activeLanguage ?: TargetLanguage.EN.code
    }.distinctUntilChanged()

    private val dailyTrendFlow = activeLangCodeFlow.flatMapLatest { langCode ->
        repo.observeDailyActivity(currentUserId, langCode)
    }

    private val unitMasteryFlow = activeLangCodeFlow.flatMapLatest { langCode ->
        repo.observeUnitMastery(currentUserId, langCode)
    }

    private val overridesFlow = combine(
        _optimisticEnv,
        _optimisticLang,
        _optimisticDarkMode
    ) { env, lang, dark ->
        UiOverrides(env, lang, dark)
    }

    val dashboardState: StateFlow<UiState<DashboardUiModel>> = combine(
        profileFlow,
        langProgressFlow,
        vocabProgressFlow,
        leaderboardFlow,
        offlinePacksFlow
    ) { profile, langList, vocabDocs, lb, packs ->
        val rawProfile = profile ?: UserProfileDoc(userId = currentUserId)
        DashboardUiModel(
            profile = rawProfile,
            activeLanguage = TargetLanguage.fromCode(rawProfile.activeLanguage),
            activeProgress = langList.firstOrNull { it.languageCode == rawProfile.activeLanguage },
            allProgress = langList,
            readiness = repo.calculateReadiness(TargetLanguage.fromCode(rawProfile.activeLanguage), null),
            vocabDeck = vocabDocs.map {
                VocabItem(
                    id = it.id,
                    languageCode = it.languageCode,
                    foreignText = it.foreignText,
                    czech = it.czech,
                    phonetic = it.phonetic,
                    exampleForeign = it.exampleForeign,
                    exampleCs = it.exampleCs,
                    level = CefrLevel.fromCode(it.level),
                    category = it.category,
                    colloquial = it.colloquial,
                    customDeck = it.customDeck,
                    repetitions = it.repetitions.toInt(),
                    intervalDays = it.intervalDays.toInt(),
                    easeFactor = it.easeFactor,
                    nextReviewMillis = it.nextReviewMillis,
                    correctCount = it.correctCount.toInt(),
                    wrongCount = it.wrongCount.toInt()
                )
            },
            offlinePacks = packs,
            leaderboard = lb,
            dailyTrend = emptyList(),
            isLocalMode = currentUserId == LocalPrefsManager.LOCAL_USER_ID
        )
    }.combine(dailyTrendFlow) { model, trend ->
        model.copy(dailyTrend = trend)
    }.combine(unitMasteryFlow) { model, mastery ->
        model.copy(unitMastery = mastery)
    }.combine(overridesFlow) { base, overrides ->
        val selectedEnvCode = overrides.envCode ?: base.profile.selectedEnvironment
        val resolvedEnv = StudyEnvironment.fromCode(selectedEnvCode)
        val effectiveProfile = base.profile.copy(
            selectedEnvironment = selectedEnvCode,
            activeLanguage = overrides.langCode ?: base.profile.activeLanguage,
            darkModeEnabled = overrides.darkMode ?: base.profile.darkModeEnabled,
            tutorVoiceGender = resolvedEnv.defaultGender.code,
            tutorAgeGroup = TutorAgeGroup.YOUNG.code
        )
        val activeLang = TargetLanguage.fromCode(effectiveProfile.activeLanguage)
        val activeProg = base.allProgress.firstOrNull { it.languageCode == activeLang.code }
        val readiness = repo.calculateReadiness(activeLang, activeProg)
        val cloudVocabDocs = base.vocabDeck.map {
            com.example.data.model.VocabProgressDoc(
                id = it.id,
                languageCode = it.languageCode,
                foreignText = it.foreignText,
                czech = it.czech,
                phonetic = it.phonetic,
                exampleForeign = it.exampleForeign,
                exampleCs = it.exampleCs,
                level = it.level.code,
                category = it.category,
                colloquial = it.colloquial,
                customDeck = it.customDeck,
                repetitions = it.repetitions.toLong(),
                intervalDays = it.intervalDays.toLong(),
                easeFactor = it.easeFactor,
                nextReviewMillis = it.nextReviewMillis,
                correctCount = it.correctCount.toLong(),
                wrongCount = it.wrongCount.toLong()
            )
        }
        val mergedVocab = repo.mergeVocabulary(
            language = activeLang,
            cloudProgress = cloudVocabDocs,
            offlineCache = emptyList(),
            currentLevel = readiness.currentLevel
        )
        base.copy(
            profile = effectiveProfile,
            activeLanguage = activeLang,
            activeProgress = activeProg,
            readiness = readiness,
            vocabDeck = mergedVocab
        )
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
        if (error is CancellationException) throw error
        Log.e(TAG, "Dashboard stream error", error)
        emit(UiState.Error(error.localizedMessage ?: "Nepodařilo se načíst studijní data."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    init {
        viewModelScope.launch {
            val res = repo.ensureUserInitialized()
            res.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Inicializace profilu se nezdařila."
            }
        }
        viewModelScope.launch {
            activeLangCodeFlow.collect { langCode ->
                if (chatLoadedForLang != langCode) {
                    chatLoadedForLang = langCode
                    _chatMessages.value = LocalPrefsManager.loadAiChatHistory(langCode)
                }
            }
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun dismissAbsenceRefresher() {
        _showAbsenceRefresher.value = false
    }

    fun setTeachingStyle(context: Context, style: TeachingStyle) {
        LocalPrefsManager.setTeachingStyle(context, style)
    }

    fun verifyAndSaveGeminiApiKey(context: Context, rawKey: String) {
        val trimmed = rawKey.trim()
        if (trimmed.isBlank()) {
            _apiKeyVerifyState.value = UiState.Error("Zadej prosím svůj Gemini API klíč.")
            return
        }
        viewModelScope.launch {
            _apiKeyVerifyState.value = UiState.Loading
            val res = aiRepo.validateUserApiKey(trimmed)
            res.onSuccess { msg ->
                LocalPrefsManager.saveUserGeminiApiKey(context, trimmed)
                _apiKeyVerifyState.value = UiState.Success(msg)
                _statusBanner.value = "Gemini API klíč uložen — AI funkce jsou odemčeny."
            }.onFailure { err ->
                _apiKeyVerifyState.value = UiState.Error(
                    err.localizedMessage ?: "API klíč se nepodařilo ověřit."
                )
            }
        }
    }

    fun clearUserGeminiApiKey(context: Context) {
        activeAiJob?.cancel()
        activeExplainJob?.cancel()
        speechManager.stopSpeaking()
        _chatMessages.value = emptyList()
        _aiChatState.value = AiChatState.Idle
        _activeSpokenMessageId.value = null
        _adaptiveExplainState.value = null
        LocalPrefsManager.clearUserGeminiApiKey(context)
        _apiKeyVerifyState.value = null
        _statusBanner.value = "Gemini API klíč byl odebrán. AI funkce jsou nyní uzamčeny."
    }

    fun clearApiKeyVerifyState() {
        _apiKeyVerifyState.value = null
    }

    fun saveLessonCheckpoint(
        context: Context,
        langCode: String,
        unitId: String,
        stageName: String,
        wordIndex: Int,
        sentenceIndex: Int
    ) {
        LocalPrefsManager.saveLessonCheckpoint(
            context = context,
            userId = currentUserId,
            langCode = langCode,
            checkpoint = LessonCheckpoint(
                unitId = unitId,
                stageName = stageName,
                wordIndex = wordIndex,
                sentenceIndex = sentenceIndex
            )
        )
    }

    fun recordLessonOutcome(unit: LessonUnit, mistakesInRun: Int, completed: Boolean) {
        viewModelScope.launch {
            repo.recordLessonOutcome(unit, mistakesInRun, completed)
        }
    }

    fun requestAlternativeExplanation(
        language: TargetLanguage,
        level: CefrLevel,
        conceptTitle: String,
        mistakeContext: String,
        style: TeachingStyle
    ) {
        if (!LocalPrefsManager.hasUserGeminiApiKey()) {
            _adaptiveExplainState.value = UiState.Error(
                "Pro AI výklad je potřeba zadat vlastní Gemini API klíč v Nastavení."
            )
            return
        }
        activeExplainJob?.cancel()
        activeExplainJob = viewModelScope.launch {
            _adaptiveExplainState.value = UiState.Loading
            var latestText = ""
            try {
                aiRepo.streamAdaptiveExplanation(
                    language = language,
                    level = level,
                    conceptTitle = conceptTitle,
                    mistakeContext = mistakeContext,
                    teachingStyle = style
                ).collect { partial ->
                    latestText = partial
                    _adaptiveExplainState.value = UiState.Success(partial)
                }
                if (latestText.isBlank()) {
                    _adaptiveExplainState.value = UiState.Error("Nepodařilo se připravit alternativní výklad.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _adaptiveExplainState.value = UiState.Error(
                    e.localizedMessage ?: "Alternativní vysvětlení se nepodařilo načíst."
                )
            }
        }
    }

    fun clearAdaptiveExplanation() {
        activeExplainJob?.cancel()
        _adaptiveExplainState.value = null
    }

    fun switchLanguage(language: TargetLanguage) {
        _optimisticLang.value = language.code
        activeAiJob?.cancel()
        _aiChatState.value = AiChatState.Idle
        _activeSpokenMessageId.value = null
        chatLoadedForLang = language.code
        _chatMessages.value = LocalPrefsManager.loadAiChatHistory(language.code)
        speechManager.stopSpeaking()
        viewModelScope.launch {
            repo.updateProfileFields(mapOf("activeLanguage" to language.code))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun switchEnvironment(env: StudyEnvironment) {
        _optimisticEnv.value = env.code
        activeAiJob?.cancel()
        _aiChatState.value = AiChatState.Idle
        _activeSpokenMessageId.value = null
        speechManager.stopSpeaking()
        viewModelScope.launch {
            repo.updateProfileFields(
                mapOf(
                    "selectedEnvironment" to env.code,
                    "tutorVoiceGender" to env.defaultGender.code,
                    "tutorAgeGroup" to TutorAgeGroup.YOUNG.code
                )
            ).onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateSettingsToggle(field: String, value: Boolean) {
        if (field == "darkModeEnabled") {
            _optimisticDarkMode.value = value
        }
        viewModelScope.launch {
            repo.updateProfileFields(mapOf(field to value))
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun reviewVocabCard(item: VocabItem, quality: Int, model: DashboardUiModel) {
        val isCorrect = quality >= 3
        val soundOn = model.profile.soundEffectsEnabled
        speechManager.playEffect(if (isCorrect) SoundEffect.SUCCESS else SoundEffect.ERROR_BOING, soundOn)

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
        model: DashboardUiModel
    ) {
        val soundOn = model.profile.soundEffectsEnabled
        speechManager.playEffect(if (isCorrect) SoundEffect.SUCCESS else SoundEffect.ERROR_BOING, soundOn)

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
            repo.completeLevelExam(
                language = model.activeLanguage,
                completedLevel = currentLevel
            ).onSuccess { nextLevel ->
                speechManager.playEffect(SoundEffect.LEVEL_UP, model.profile.soundEffectsEnabled)
                _statusBanner.value = if (nextLevel != currentLevel) {
                    "Gratulujeme ($scorePercent %)! Postupuješ na úroveň ${nextLevel.code} (${model.activeLanguage.czechName})."
                } else {
                    "Mistrovství! Zkouška ${currentLevel.code} (${model.activeLanguage.czechName}) splněna na $scorePercent %."
                }
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Uložení výsledku zkoušky selhalo."
            }
        }
    }

    fun completePlacementTest(context: Context, evaluatedLevel: CefrLevel, model: DashboardUiModel) {
        LocalPrefsManager.setPlacementCompleted(context, currentUserId, model.activeLanguage.code)
        viewModelScope.launch {
            repo.applyPlacementResult(model.activeLanguage, evaluatedLevel)
                .onSuccess { lvl ->
                    _statusBanner.value = if (lvl == CefrLevel.A1) {
                        "Začínáš od základů A1 (${model.activeLanguage.czechName})."
                    } else {
                        "Rozřazení dokončeno: startuješ na úrovni ${lvl.code}. Přeskočené lekce najdeš v Opakování."
                    }
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Uložení výsledku rozřazovacího testu selhalo."
                }
        }
    }

    fun resetAllProgress(context: Context) {
        activeAiJob?.cancel()
        activeExplainJob?.cancel()
        speechManager.stopSpeaking()
        _chatMessages.value = emptyList()
        _aiChatState.value = AiChatState.Idle
        _activeSpokenMessageId.value = null
        _adaptiveExplainState.value = null
        _showAbsenceRefresher.value = false
        _optimisticLang.value = TargetLanguage.EN.code
        absenceChecked = false
        LocalPrefsManager.clearPlacementsForUser(context, currentUserId)

        viewModelScope.launch {
            repo.resetAllProgress()
                .onSuccess {
                    _optimisticLang.value = null
                    _statusBanner.value = "Veškerý postup byl vymazán. Začínáš znovu od nuly (A1)."
                }
                .onFailure { err ->
                    _optimisticLang.value = null
                    _statusBanner.value = err.localizedMessage ?: "Vymazání postupu se nezdařilo."
                }
        }
    }

    fun sendAiTutorMessage(
        text: String,
        model: DashboardUiModel,
        speakReply: Boolean = true
    ) {
        if (!LocalPrefsManager.hasUserGeminiApiKey()) {
            _aiChatState.value = AiChatState.Error(
                "AI Tutor vyžaduje vlastní Gemini API klíč. Zadej ho v Nastavení."
            )
            return
        }
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        speechManager.clearSpeechError()
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = trimmed
        )
        val historyBefore = _chatMessages.value
        val afterUser = historyBefore + userMsg
        _chatMessages.value = afterUser
        LocalPrefsManager.saveAiChatHistory(model.activeLanguage.code, afterUser)

        val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
        val gender = env.defaultGender
        val age = TutorAgeGroup.YOUNG
        val level = CefrLevel.fromCode(model.activeProgress?.currentLevel)
        val diff = model.activeProgress?.adaptiveDifficulty ?: 1.0

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _aiChatState.value = AiChatState.Streaming("")
            var finalReply = ""
            val tutorMsgId = UUID.randomUUID().toString()
            var earlySpeakStarted = false
            try {
                aiRepo.streamTutorReply(
                    userMessage = trimmed,
                    history = historyBefore,
                    language = model.activeLanguage,
                    level = level,
                    environment = env,
                    voiceGender = gender,
                    ageGroup = age,
                    adaptiveDifficulty = diff
                ).collect { partial ->
                    finalReply = partial
                    _aiChatState.value = AiChatState.Streaming(partial)
                    if (!earlySpeakStarted && speakReply && partial.contains("[CZ:", ignoreCase = true)) {
                        val earlySpoken = parseTutorReply(partial).spokenText
                        if (earlySpoken.isNotBlank()) {
                            earlySpeakStarted = true
                            _activeSpokenMessageId.value = tutorMsgId
                            speechManager.speak(
                                text = earlySpoken,
                                language = model.activeLanguage,
                                voiceGender = gender,
                                ageGroup = age,
                                environment = env
                            )
                        }
                    }
                }

                val parsed = parseTutorReply(finalReply)
                val tutorMsg = ChatMessage(
                    id = tutorMsgId,
                    fromUser = false,
                    text = parsed.spokenText.ifBlank { finalReply },
                    czechTranslation = parsed.czechTranslation,
                    czechHint = parsed.czechHint,
                    action = null
                )

                if (speakReply && !earlySpeakStarted && tutorMsg.text.isNotBlank()) {
                    _activeSpokenMessageId.value = tutorMsg.id
                    speechManager.speak(
                        text = tutorMsg.text,
                        language = model.activeLanguage,
                        voiceGender = gender,
                        ageGroup = age,
                        environment = env
                    )
                } else if (!speakReply) {
                    _activeSpokenMessageId.value = null
                }

                val updatedChat = _chatMessages.value + tutorMsg
                _chatMessages.value = updatedChat
                LocalPrefsManager.saveAiChatHistory(model.activeLanguage.code, updatedChat)
                _aiChatState.value = AiChatState.Idle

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
                _aiChatState.value = AiChatState.Error("AI tutor neodpověděl včas. Zkus to prosím znovu.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor error", e)
                _aiChatState.value = AiChatState.Error(e.localizedMessage ?: "AI konverzace selhala.")
            }
        }
    }

    fun startNewAiConversation(model: DashboardUiModel) {
        activeAiJob?.cancel()
        speechManager.stopSpeaking()
        _aiChatState.value = AiChatState.Idle
        _activeSpokenMessageId.value = null
        _chatMessages.value = emptyList()
        LocalPrefsManager.clearAiChatHistory(model.activeLanguage.code)
        requestProactiveTutorTopic(model, speakReply = true)
    }

    fun requestProactiveTutorTopic(
        model: DashboardUiModel,
        speakReply: Boolean = true
    ) {
        if (!LocalPrefsManager.hasUserGeminiApiKey()) return
        if (_aiChatState.value is AiChatState.Streaming) return
        val env = StudyEnvironment.fromCode(model.profile.selectedEnvironment)
        val gender = env.defaultGender
        val age = TutorAgeGroup.YOUNG
        val level = CefrLevel.fromCode(model.activeProgress?.currentLevel)
        val diff = model.activeProgress?.adaptiveDifficulty ?: 1.0
        val isGreetingStart = _chatMessages.value.isEmpty()

        if (isGreetingStart) {
            val instant = aiRepo.instantOpeningGreeting(model.activeLanguage, level)
            val tutorMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                fromUser = false,
                text = instant.spokenText,
                czechTranslation = instant.czechTranslation,
                czechHint = instant.czechHint,
                action = null
            )
            val updated = _chatMessages.value + tutorMsg
            _chatMessages.value = updated
            LocalPrefsManager.saveAiChatHistory(model.activeLanguage.code, updated)
            _aiChatState.value = AiChatState.Idle
            if (speakReply && tutorMsg.text.isNotBlank()) {
                _activeSpokenMessageId.value = tutorMsg.id
                speechManager.speak(
                    text = tutorMsg.text,
                    language = model.activeLanguage,
                    voiceGender = gender,
                    ageGroup = age,
                    environment = env
                )
            }
            return
        }

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            _aiChatState.value = AiChatState.Streaming("")
            var starterText = ""
            val tutorMsgId = UUID.randomUUID().toString()
            var earlySpeakStarted = false
            try {
                aiRepo.streamProactiveStarter(
                    language = model.activeLanguage,
                    level = level,
                    environment = env,
                    voiceGender = gender,
                    ageGroup = age,
                    adaptiveDifficulty = diff,
                    isGreetingStart = false
                ).collect { partial ->
                    starterText = partial
                    _aiChatState.value = AiChatState.Streaming(partial)
                    if (!earlySpeakStarted && speakReply && partial.contains("[CZ:", ignoreCase = true)) {
                        val earlySpoken = parseTutorReply(partial).spokenText
                        if (earlySpoken.isNotBlank()) {
                            earlySpeakStarted = true
                            _activeSpokenMessageId.value = tutorMsgId
                            speechManager.speak(
                                text = earlySpoken,
                                language = model.activeLanguage,
                                voiceGender = gender,
                                ageGroup = age,
                                environment = env
                            )
                        }
                    }
                }

                val parsed = parseTutorReply(starterText)
                val tutorMsg = ChatMessage(
                    id = tutorMsgId,
                    fromUser = false,
                    text = parsed.spokenText.ifBlank { starterText },
                    czechTranslation = parsed.czechTranslation,
                    czechHint = parsed.czechHint,
                    action = null
                )

                if (speakReply && !earlySpeakStarted && tutorMsg.text.isNotBlank()) {
                    _activeSpokenMessageId.value = tutorMsg.id
                    speechManager.speak(
                        text = tutorMsg.text,
                        language = model.activeLanguage,
                        voiceGender = gender,
                        ageGroup = age,
                        environment = env
                    )
                } else if (!speakReply) {
                    _activeSpokenMessageId.value = null
                }

                val updated = _chatMessages.value + tutorMsg
                _chatMessages.value = updated
                LocalPrefsManager.saveAiChatHistory(model.activeLanguage.code, updated)
                _aiChatState.value = AiChatState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor proactive topic timeout", e)
                _aiChatState.value = AiChatState.Error("AI tutor neodpověděl včas. Zkus klepnout na Znovu.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor proactive topic error", e)
                _aiChatState.value = AiChatState.Error(e.localizedMessage ?: "Nepodařilo se vygenerovat úvodní zprávu.")
            }
        }
    }

    private companion object {
        const val TAG = "MainVM"
    }
}
