package com.example.data.remote

import com.example.core.LocalPrefsManager
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LocalLanguageProgressEntity
import com.example.data.local.LocalProfileEntity
import com.example.data.local.OfflineDao
import com.example.data.local.OfflinePackEntity
import com.example.data.local.OfflineVocabEntity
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
import com.example.data.model.TutorAgeGroup
import com.example.data.model.UserProfileDoc
import com.example.data.model.VocabItem
import com.example.data.model.VocabProgressDoc
import com.example.data.seed.CurriculumPart1
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

class LanguageRepository(
    private val offlineDao: OfflineDao
) {
    private val initMutex = Mutex()
    private var initialized = false

    private val localUid: String = LocalPrefsManager.LOCAL_USER_ID

    fun observeUserProfile(uid: String = localUid): Flow<UserProfileDoc?> {
        return offlineDao.observeLocalProfile(localUid).map { entity ->
            entity?.let {
                UserProfileDoc(
                    id = it.userId,
                    userId = it.userId,
                    displayName = it.displayName,
                    photoUrl = null,
                    activeLanguage = it.activeLanguage,
                    hobbies = emptyList(),
                    xp = it.xp,
                    streakDays = it.streakDays,
                    dailyChallengesCompleted = it.dailyChallengesCompleted,
                    selectedEnvironment = it.selectedEnvironment,
                    tutorVoiceGender = StudyEnvironment.fromCode(it.selectedEnvironment).defaultGender.code,
                    tutorAgeGroup = TutorAgeGroup.YOUNG.code,
                    humorEnabled = false,
                    soundEffectsEnabled = it.soundEffectsEnabled,
                    socialShareEnabled = false,
                    darkModeEnabled = it.darkModeEnabled,
                    onboardingCompleted = true,
                    lastActiveEpochDay = it.lastActiveEpochDay
                )
            }
        }
    }

    fun observeLanguageProgress(uid: String = localUid): Flow<List<LanguageProgressDoc>> {
        return offlineDao.observeLocalLanguageProgress(localUid).map { list ->
            list.map {
                LanguageProgressDoc(
                    id = it.languageCode,
                    userId = it.userId,
                    languageCode = it.languageCode,
                    currentLevel = it.currentLevel,
                    adaptiveDifficulty = it.adaptiveDifficulty,
                    xp = it.xp,
                    wordsMastered = it.wordsMastered,
                    grammarTenseScore = it.grammarTenseScore,
                    grammarArticlesScore = it.grammarArticlesScore,
                    grammarPrepositionsScore = it.grammarPrepositionsScore,
                    grammarConditionalsScore = it.grammarConditionalsScore,
                    grammarPhrasalScore = it.grammarPhrasalScore,
                    vocabScore = it.vocabScore,
                    listeningScore = it.listeningScore,
                    speakingScore = it.speakingScore
                )
            }
        }
    }

    fun observeVocabProgress(uid: String = localUid): Flow<List<VocabProgressDoc>> {
        return offlineDao.observeAllLocalVocab().map { list ->
            list.map {
                VocabProgressDoc(
                    id = it.id,
                    userId = localUid,
                    languageCode = it.languageCode,
                    foreignText = it.foreignText,
                    czech = it.czech,
                    phonetic = it.phonetic,
                    exampleForeign = it.exampleForeign,
                    exampleCs = it.exampleCs,
                    level = it.levelCode,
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
        }
    }

    fun observeDailyActivity(uid: String = localUid, languageCode: String): Flow<List<DailyProgressPoint>> {
        val formatter = SimpleDateFormat("d. M.", Locale.getDefault())
        return offlineDao.observeDailyActivity(localUid, languageCode).map { rows ->
            val trimmed = rows.sortedBy { it.epochDay }.takeLast(7)
            trimmed.map { row ->
                DailyProgressPoint(
                    epochDay = row.epochDay,
                    dateLabel = formatter.format(Date(row.epochDay * 86_400_000L)),
                    xpEarned = row.xpEarned,
                    overallPercent = row.overallPercent
                )
            }
        }
    }

    fun observeLeaderboard(uid: String = localUid): Flow<List<LeaderboardEntryDoc>> {
        return combine(
            offlineDao.observeLocalProfile(localUid),
            offlineDao.observeLocalLanguageProgress(localUid)
        ) { profile, langList ->
            if (profile == null) {
                emptyList()
            } else {
                val activeProg = langList.firstOrNull { it.languageCode == profile.activeLanguage }
                val totalMastered = langList.sumOf { it.wordsMastered }
                listOf(
                    LeaderboardEntryDoc(
                        id = profile.userId,
                        userId = profile.userId,
                        displayName = "Tvůj pokrok v telefonu",
                        activeLanguage = profile.activeLanguage,
                        xp = profile.xp,
                        streakDays = profile.streakDays,
                        currentLevel = activeProg?.currentLevel ?: CefrLevel.A1.code,
                        wordsMastered = totalMastered,
                        publicVisible = false
                    )
                )
            }
        }
    }

    fun observeOfflinePacks(): Flow<List<OfflinePackEntity>> = offlineDao.observeDownloadedPacks()

    fun observeOfflineVocab(languageCode: String): Flow<List<OfflineVocabEntity>> =
        offlineDao.observeVocabByLanguage(languageCode)

    fun observeUnitMastery(uid: String = localUid, languageCode: String): Flow<List<UnitMasteryEntity>> =
        offlineDao.observeUnitMastery(localUid, languageCode)

    suspend fun recordLessonOutcome(
        unit: LessonUnit,
        mistakesInRun: Int,
        completed: Boolean
    ): Result<Unit> {
        return try {
            val rowId = "${localUid}_${unit.id}"
            val existing = offlineDao.getUnitMasteryById(rowId)
            val prevCompleted = existing?.completedCount ?: 0
            val prevMistakes = existing?.mistakeCount ?: 0
            val updatedMistakes = when {
                completed && mistakesInRun == 0 -> (prevMistakes - 1).coerceAtLeast(0)
                else -> (prevMistakes + mistakesInRun).coerceIn(0, 999)
            }
            offlineDao.upsertUnitMastery(
                UnitMasteryEntity(
                    id = rowId,
                    userId = localUid,
                    languageCode = unit.languageCode,
                    unitId = unit.id,
                    lessonNumber = unit.lessonNumber,
                    levelCode = unit.level.code,
                    completedCount = prevCompleted + if (completed) 1 else 0,
                    mistakeCount = updatedMistakes,
                    lastPracticedMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun ensureTodayActivityRecorded(
        languageCode: String,
        xpAdded: Int,
        overallPercent: Int
    ) {
        val today = System.currentTimeMillis() / 86_400_000L
        val id = "${localUid}_${languageCode}_${today}"
        val existing = offlineDao.getDailyActivityById(id)
        offlineDao.upsertDailyActivity(
            DailyActivityEntity(
                id = id,
                userId = localUid,
                languageCode = languageCode,
                epochDay = today,
                xpEarned = (existing?.xpEarned ?: 0) + xpAdded,
                overallPercent = overallPercent.coerceIn(0, 100)
            )
        )
    }

    suspend fun ensureUserInitialized(forceCheck: Boolean = false): Result<Unit> {
        return initMutex.withLock {
            ensureUserInitializedInternal(forceCheck)
        }
    }

    private suspend fun ensureUserInitializedInternal(forceCheck: Boolean = false): Result<Unit> {
        return try {
            if (!forceCheck && initialized) {
                return Result.success(Unit)
            }
            val todayEpochDay = System.currentTimeMillis() / 86_400_000L
            val existingLocal = offlineDao.getLocalProfile(localUid)
            if (existingLocal == null) {
                offlineDao.upsertLocalProfile(
                    LocalProfileEntity(
                        userId = localUid,
                        displayName = "Student",
                        activeLanguage = TargetLanguage.EN.code,
                        xp = 0L,
                        streakDays = 1L,
                        dailyChallengesCompleted = 0L,
                        selectedEnvironment = StudyEnvironment.MINIMAL.code,
                        tutorVoiceGender = StudyEnvironment.MINIMAL.defaultGender.code,
                        tutorAgeGroup = TutorAgeGroup.YOUNG.code,
                        soundEffectsEnabled = true,
                        darkModeEnabled = false,
                        lastActiveEpochDay = todayEpochDay
                    )
                )
            }

            for (lang in TargetLanguage.entries) {
                val existingProg = offlineDao.getLocalLanguageProgress(localUid, lang.code)
                if (existingProg == null) {
                    offlineDao.upsertLocalLanguageProgress(defaultLocalLangProgress(lang.code))
                    ensureTodayActivityRecorded(lang.code, xpAdded = 0, overallPercent = 0)
                } else {
                    val todayId = "${localUid}_${lang.code}_${todayEpochDay}"
                    if (offlineDao.getDailyActivityById(todayId) == null) {
                        val readiness = calculateReadiness(
                            lang,
                            LanguageProgressDoc(
                                languageCode = existingProg.languageCode,
                                currentLevel = existingProg.currentLevel,
                                vocabScore = existingProg.vocabScore,
                                grammarTenseScore = existingProg.grammarTenseScore,
                                grammarArticlesScore = existingProg.grammarArticlesScore,
                                grammarPrepositionsScore = existingProg.grammarPrepositionsScore,
                                grammarConditionalsScore = existingProg.grammarConditionalsScore,
                                grammarPhrasalScore = existingProg.grammarPhrasalScore,
                                listeningScore = existingProg.listeningScore,
                                speakingScore = existingProg.speakingScore
                            )
                        )
                        ensureTodayActivityRecorded(lang.code, xpAdded = 0, overallPercent = readiness.overallPercent)
                    }
                }
            }

            initialized = true
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetAllProgress(): Result<Unit> {
        return initMutex.withLock {
            try {
                initialized = false
                val prevLocal = offlineDao.getLocalProfile(localUid)
                offlineDao.clearAllUserData(localUid)
                ensureUserInitializedInternal(forceCheck = true).getOrThrow()
                if (prevLocal != null) {
                    offlineDao.getLocalProfile(localUid)?.let { fresh ->
                        offlineDao.upsertLocalProfile(
                            fresh.copy(
                                darkModeEnabled = prevLocal.darkModeEnabled,
                                soundEffectsEnabled = prevLocal.soundEffectsEnabled
                            )
                        )
                    }
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun updateProfileFields(updates: Map<String, Any>): Result<Unit> {
        return try {
            ensureUserInitialized().getOrThrow()
            val existing = offlineDao.getLocalProfile(localUid) ?: return Result.success(Unit)
            val updated = existing.copy(
                activeLanguage = (updates["activeLanguage"] as? String) ?: existing.activeLanguage,
                selectedEnvironment = (updates["selectedEnvironment"] as? String) ?: existing.selectedEnvironment,
                tutorVoiceGender = (updates["tutorVoiceGender"] as? String) ?: existing.tutorVoiceGender,
                tutorAgeGroup = (updates["tutorAgeGroup"] as? String) ?: existing.tutorAgeGroup,
                soundEffectsEnabled = (updates["soundEffectsEnabled"] as? Boolean) ?: existing.soundEffectsEnabled,
                darkModeEnabled = (updates["darkModeEnabled"] as? Boolean) ?: existing.darkModeEnabled,
                streakDays = (updates["streakDays"] as? Long) ?: existing.streakDays,
                lastActiveEpochDay = (updates["lastActiveEpochDay"] as? Long) ?: existing.lastActiveEpochDay
            )
            offlineDao.upsertLocalProfile(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markActiveToday(currentStreak: Long, previousEpochDay: Long): Result<Unit> {
        val today = System.currentTimeMillis() / 86_400_000L
        if (today <= previousEpochDay) return Result.success(Unit)
        val nextStreak = if (today - previousEpochDay == 1L) currentStreak + 1L else 1L
        return updateProfileFields(
            mapOf(
                "streakDays" to nextStreak,
                "lastActiveEpochDay" to today
            )
        )
    }

    suspend fun recordCardReview(
        item: VocabItem,
        quality: Int,
        currentProgress: LanguageProgressDoc?,
        globalXp: Long,
        @Suppress("UNUSED_PARAMETER") globalStreak: Long
    ): Result<Unit> {
        val isCorrect = quality >= 3
        val newReps = if (isCorrect) item.repetitions + 1 else 0
        val newInterval = when {
            !isCorrect -> 1
            newReps == 1 -> 1
            newReps == 2 -> 6
            else -> (item.intervalDays * item.easeFactor).roundToInt().coerceAtLeast(1)
        }
        val newEase = (item.easeFactor + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)))
            .coerceIn(1.3, 3.2)
        val nextReview = System.currentTimeMillis() + newInterval * 86_400_000L
        val newCorrect = item.correctCount + if (isCorrect) 1 else 0
        val newWrong = item.wrongCount + if (!isCorrect) 1 else 0
        val safeCategory = item.category.ifBlank { "Obecné" }.take(40)
        val safeCardId = item.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "card_default" }.take(120)

        val xpGain = if (isCorrect) 15L else 4L
        val baseDiff = currentProgress?.adaptiveDifficulty ?: 1.0
        val nextDiff = (if (isCorrect) baseDiff + 0.04 else baseDiff - 0.06).coerceIn(0.6, 1.8)
        val prevVocab = currentProgress?.vocabScore ?: 0L
        val nextVocab = (prevVocab + if (isCorrect) 6L else 0L).coerceIn(0L, 100L)
        val prevMastered = currentProgress?.wordsMastered ?: 0L
        val masteredDelta = if (isCorrect && item.repetitions == 0 && newReps >= 1) 1L else 0L
        val nextLangXp = (currentProgress?.xp ?: 0L) + xpGain
        val nextGlobalXp = (globalXp + xpGain).coerceIn(0L, 10_000_000L)

        return try {
            ensureUserInitialized().getOrThrow()

            offlineDao.upsertVocab(
                listOf(
                    OfflineVocabEntity(
                        id = safeCardId,
                        languageCode = item.languageCode,
                        foreignText = item.foreignText,
                        czech = item.czech,
                        phonetic = item.phonetic,
                        exampleForeign = item.exampleForeign,
                        exampleCs = item.exampleCs,
                        levelCode = item.level.code,
                        category = safeCategory,
                        colloquial = item.colloquial,
                        literalMeaningNote = item.literalMeaningNote,
                        customDeck = item.customDeck,
                        repetitions = newReps,
                        intervalDays = newInterval,
                        easeFactor = newEase,
                        nextReviewMillis = nextReview,
                        correctCount = newCorrect,
                        wrongCount = newWrong
                    )
                )
            )

            val existingLang = offlineDao.getLocalLanguageProgress(localUid, item.languageCode)
            offlineDao.upsertLocalLanguageProgress(
                (existingLang ?: defaultLocalLangProgress(item.languageCode)).copy(
                    adaptiveDifficulty = nextDiff,
                    vocabScore = nextVocab,
                    wordsMastered = prevMastered + masteredDelta,
                    xp = nextLangXp
                )
            )

            offlineDao.getLocalProfile(localUid)?.let { prof ->
                offlineDao.upsertLocalProfile(prof.copy(xp = nextGlobalXp))
            }

            val updatedDoc = (currentProgress ?: LanguageProgressDoc(languageCode = item.languageCode)).copy(
                vocabScore = nextVocab,
                wordsMastered = prevMastered + masteredDelta,
                adaptiveDifficulty = nextDiff,
                xp = nextLangXp
            )
            val readiness = calculateReadiness(TargetLanguage.fromCode(item.languageCode), updatedDoc)
            ensureTodayActivityRecorded(item.languageCode, xpGain.toInt(), readiness.overallPercent)

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordSkillPractice(
        languageCode: String,
        topic: GrammarTopic?,
        listeningDelta: Long = 0L,
        speakingDelta: Long = 0L,
        isCorrect: Boolean,
        isDailyChallenge: Boolean = false,
        currentProgress: LanguageProgressDoc?,
        globalXp: Long
    ): Result<Unit> {
        val xpGain = if (isCorrect) 20L else 5L
        val delta = if (isCorrect) 6L else -2L
        val baseDiff = currentProgress?.adaptiveDifficulty ?: 1.0
        val nextDiff = (if (isCorrect) baseDiff + 0.05 else baseDiff - 0.05).coerceIn(0.6, 1.8)
        val nextLangXp = ((currentProgress?.xp ?: 0L) + xpGain).coerceIn(0L, 10_000_000L)
        val nextGlobalXp = (globalXp + xpGain).coerceIn(0L, 10_000_000L)

        val nextTense = if (topic == GrammarTopic.TENSES) ((currentProgress?.grammarTenseScore ?: 0L) + delta).coerceIn(0L, 100L) else (currentProgress?.grammarTenseScore ?: 0L)
        val nextArticles = if (topic == GrammarTopic.ARTICLES) ((currentProgress?.grammarArticlesScore ?: 0L) + delta).coerceIn(0L, 100L) else (currentProgress?.grammarArticlesScore ?: 0L)
        val nextPrep = if (topic == GrammarTopic.PREPOSITIONS) ((currentProgress?.grammarPrepositionsScore ?: 0L) + delta).coerceIn(0L, 100L) else (currentProgress?.grammarPrepositionsScore ?: 0L)
        val nextCond = if (topic == GrammarTopic.CONDITIONALS) ((currentProgress?.grammarConditionalsScore ?: 0L) + delta).coerceIn(0L, 100L) else (currentProgress?.grammarConditionalsScore ?: 0L)
        val nextPhras = if (topic == GrammarTopic.PHRASALS) ((currentProgress?.grammarPhrasalScore ?: 0L) + delta).coerceIn(0L, 100L) else (currentProgress?.grammarPhrasalScore ?: 0L)
        val nextListen = if (listeningDelta != 0L) ((currentProgress?.listeningScore ?: 0L) + listeningDelta).coerceIn(0L, 100L) else (currentProgress?.listeningScore ?: 0L)
        val nextSpeak = if (speakingDelta != 0L) ((currentProgress?.speakingScore ?: 0L) + speakingDelta).coerceIn(0L, 100L) else (currentProgress?.speakingScore ?: 0L)

        return try {
            ensureUserInitialized().getOrThrow()

            val existingLang = offlineDao.getLocalLanguageProgress(localUid, languageCode)
            offlineDao.upsertLocalLanguageProgress(
                (existingLang ?: defaultLocalLangProgress(languageCode)).copy(
                    adaptiveDifficulty = nextDiff,
                    xp = nextLangXp,
                    grammarTenseScore = nextTense,
                    grammarArticlesScore = nextArticles,
                    grammarPrepositionsScore = nextPrep,
                    grammarConditionalsScore = nextCond,
                    grammarPhrasalScore = nextPhras,
                    listeningScore = nextListen,
                    speakingScore = nextSpeak
                )
            )

            offlineDao.getLocalProfile(localUid)?.let { prof ->
                offlineDao.upsertLocalProfile(
                    prof.copy(
                        xp = nextGlobalXp,
                        dailyChallengesCompleted = prof.dailyChallengesCompleted + if (isDailyChallenge) 1L else 0L
                    )
                )
            }

            val updatedDoc = (currentProgress ?: LanguageProgressDoc(languageCode = languageCode)).copy(
                grammarTenseScore = nextTense,
                grammarArticlesScore = nextArticles,
                grammarPrepositionsScore = nextPrep,
                grammarConditionalsScore = nextCond,
                grammarPhrasalScore = nextPhras,
                listeningScore = nextListen,
                speakingScore = nextSpeak,
                xp = nextLangXp
            )
            val readiness = calculateReadiness(TargetLanguage.fromCode(languageCode), updatedDoc)
            ensureTodayActivityRecorded(languageCode, xpGain.toInt(), readiness.overallPercent)

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importCustomVocabList(
        languageCode: String,
        level: CefrLevel,
        rawText: String
    ): Result<Int> {
        return try {
            ensureUserInitialized().getOrThrow()
            val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val offlineBatch = mutableListOf<OfflineVocabEntity>()
            for (line in lines.take(40)) {
                val parts = when {
                    line.contains(";") -> line.split(";", limit = 3)
                    line.contains("\t") -> line.split("\t", limit = 3)
                    line.contains(" - ") -> line.split(" - ", limit = 3)
                    line.contains(",") -> line.split(",", limit = 3)
                    else -> continue
                }.map { it.trim() }

                if (parts.size < 2 || parts[0].isBlank() || parts[1].isBlank()) continue
                val foreign = parts[0].take(120)
                val czech = parts[1].take(120)
                val example = parts.getOrNull(2)?.take(250).orEmpty()
                val cardId = "custom_${languageCode.lowercase()}_${UUID.randomUUID().toString().take(8)}"

                offlineBatch.add(
                    OfflineVocabEntity(
                        id = cardId,
                        languageCode = languageCode,
                        foreignText = foreign,
                        czech = czech,
                        phonetic = "",
                        exampleForeign = example,
                        exampleCs = "",
                        levelCode = level.code,
                        category = "Vlastní seznam",
                        colloquial = false,
                        literalMeaningNote = "",
                        customDeck = true,
                        repetitions = 0,
                        intervalDays = 0,
                        easeFactor = 2.5,
                        nextReviewMillis = 0L,
                        correctCount = 0,
                        wrongCount = 0
                    )
                )
            }
            if (offlineBatch.isNotEmpty()) {
                offlineDao.upsertVocab(offlineBatch)
            }
            Result.success(offlineBatch.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadOfflinePack(language: TargetLanguage, level: CefrLevel): Result<Int> {
        return try {
            val cards = CurriculumPart1.seedVocabulary.filter {
                it.languageCode == language.code && it.level == level
            }.ifEmpty {
                CurriculumPart1.seedVocabulary.filter { it.languageCode == language.code }
            }
            val entities = cards.map {
                OfflineVocabEntity(
                    id = it.id,
                    languageCode = it.languageCode,
                    foreignText = it.foreignText,
                    czech = it.czech,
                    phonetic = it.phonetic,
                    exampleForeign = it.exampleForeign,
                    exampleCs = it.exampleCs,
                    levelCode = it.level.code,
                    category = it.category,
                    colloquial = it.colloquial,
                    literalMeaningNote = it.literalMeaningNote,
                    customDeck = it.customDeck,
                    repetitions = it.repetitions,
                    intervalDays = it.intervalDays,
                    easeFactor = it.easeFactor,
                    nextReviewMillis = it.nextReviewMillis,
                    correctCount = it.correctCount,
                    wrongCount = it.wrongCount
                )
            }
            offlineDao.upsertVocab(entities)
            offlineDao.upsertPack(
                OfflinePackEntity(
                    packId = "${language.code}_${level.code}",
                    languageCode = language.code,
                    levelCode = level.code,
                    titleCs = "${language.czechName} • Úroveň ${level.code}",
                    wordCount = entities.size,
                    downloadedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(entities.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeOfflinePack(pack: OfflinePackEntity) {
        offlineDao.deletePack(pack.packId)
        offlineDao.deletePackVocab(pack.languageCode, pack.levelCode)
    }

    suspend fun completeLevelExam(
        language: TargetLanguage,
        completedLevel: CefrLevel
    ): Result<CefrLevel> {
        return try {
            ensureUserInitialized().getOrThrow()
            val nextLevelCode = completedLevel.nextLevel ?: completedLevel.code
            val nextCefr = CefrLevel.fromCode(nextLevelCode)
            val existing = offlineDao.getLocalLanguageProgress(localUid, language.code)
            offlineDao.upsertLocalLanguageProgress(
                (existing ?: defaultLocalLangProgress(language.code)).copy(currentLevel = nextLevelCode)
            )
            Result.success(nextCefr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun applyPlacementResult(
        language: TargetLanguage,
        evaluatedLevel: CefrLevel
    ): Result<CefrLevel> {
        return try {
            ensureUserInitialized().getOrThrow()
            val existing = offlineDao.getLocalLanguageProgress(localUid, language.code)
            offlineDao.upsertLocalLanguageProgress(
                (existing ?: defaultLocalLangProgress(language.code)).copy(currentLevel = evaluatedLevel.code)
            )

            // Mark units strictly below the evaluated CEFR level as completed so they populate Opakování (Review)
            if (evaluatedLevel.ordinal > 0) {
                val now = System.currentTimeMillis()
                CurriculumPart1.lessonUnitsForLanguage(language.code)
                    .filter { it.level.ordinal < evaluatedLevel.ordinal }
                    .forEach { unit ->
                        val rowId = "${localUid}_${unit.id}"
                        val prev = offlineDao.getUnitMasteryById(rowId)
                        offlineDao.upsertUnitMastery(
                            UnitMasteryEntity(
                                id = rowId,
                                userId = localUid,
                                languageCode = language.code,
                                unitId = unit.id,
                                lessonNumber = unit.lessonNumber,
                                levelCode = unit.level.code,
                                completedCount = (prev?.completedCount ?: 0).coerceAtLeast(1),
                                mistakeCount = prev?.mistakeCount ?: 0,
                                lastPracticedMillis = now
                            )
                        )
                    }
            }

            Result.success(evaluatedLevel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun calculateReadiness(language: TargetLanguage, progress: LanguageProgressDoc?): LevelReadiness {
        val current = CefrLevel.fromCode(progress?.currentLevel)
        val next = current.nextLevel?.let { CefrLevel.fromCode(it) }
        val minVocab = if (current == CefrLevel.C2) 85 else 65
        val minGrammar = if (current == CefrLevel.C2) 85 else 65
        val minListen = if (current == CefrLevel.C2) 80 else 60
        val minSpeak = if (current == CefrLevel.C2) 75 else 55

        if (progress == null) {
            return LevelReadiness(
                language = language,
                currentLevel = CefrLevel.A1,
                nextLevel = CefrLevel.A2,
                overallPercent = 0,
                missingRequirementsCs = listOf(
                    "Slovní zásoba: potřebuješ $minVocab % (máš 0 %)",
                    "Gramatika: potřebuješ $minGrammar % (máš 0 %)",
                    "Poslech: potřebuješ $minListen % (máš 0 %)",
                    "Mluvený projev: potřebuješ $minSpeak % (máš 0 %)"
                ),
                examUnlocked = false
            )
        }

        val grammarAvg = ((progress.grammarTenseScore +
            progress.grammarArticlesScore +
            progress.grammarPrepositionsScore +
            progress.grammarConditionalsScore +
            progress.grammarPhrasalScore) / 5.0).roundToInt()

        val overall = ((progress.vocabScore * 0.30 +
            grammarAvg * 0.30 +
            progress.listeningScore * 0.20 +
            progress.speakingScore * 0.20)).roundToInt().coerceIn(0, 100)

        val missing = mutableListOf<String>()
        if (progress.vocabScore < minVocab) {
            missing.add("Slovní zásoba: potřebuješ $minVocab % (máš ${progress.vocabScore} %)")
        }
        if (grammarAvg < minGrammar) {
            missing.add("Gramatika: potřebuješ $minGrammar % (máš $grammarAvg %)")
        }
        if (progress.listeningScore < minListen) {
            missing.add("Poslech: potřebuješ $minListen % (máš ${progress.listeningScore} %)")
        }
        if (progress.speakingScore < minSpeak) {
            missing.add("Mluvený projev: potřebuješ $minSpeak % (máš ${progress.speakingScore} %)")
        }

        return LevelReadiness(
            language = language,
            currentLevel = current,
            nextLevel = next,
            overallPercent = overall,
            missingRequirementsCs = missing,
            examUnlocked = overall >= 60 && missing.size <= 1
        )
    }

    fun mergeVocabulary(
        language: TargetLanguage,
        cloudProgress: List<VocabProgressDoc>,
        offlineCache: List<OfflineVocabEntity>,
        currentLevel: CefrLevel = CefrLevel.A1
    ): List<VocabItem> {
        val savedById = cloudProgress.filter { it.languageCode == language.code }.associateBy { it.id }
        val offlineById = offlineCache.filter { it.languageCode == language.code }.associateBy { it.id }

        val seedMerged = CurriculumPart1.seedVocabulary
            .filter { it.languageCode == language.code }
            .map { seed ->
                val saved = savedById[seed.id]
                val off = offlineById[seed.id]
                when {
                    saved != null -> seed.copy(
                        repetitions = saved.repetitions.toInt(),
                        intervalDays = saved.intervalDays.toInt(),
                        easeFactor = saved.easeFactor,
                        nextReviewMillis = saved.nextReviewMillis,
                        correctCount = saved.correctCount.toInt(),
                        wrongCount = saved.wrongCount.toInt()
                    )
                    off != null -> seed.copy(
                        repetitions = off.repetitions,
                        intervalDays = off.intervalDays,
                        easeFactor = off.easeFactor,
                        nextReviewMillis = off.nextReviewMillis,
                        correctCount = off.correctCount,
                        wrongCount = off.wrongCount
                    )
                    else -> seed
                }
            }

        val customSaved = savedById.values.filter { it.customDeck }.map { doc ->
            VocabItem(
                id = doc.id,
                languageCode = doc.languageCode,
                foreignText = doc.foreignText,
                czech = doc.czech,
                phonetic = doc.phonetic,
                exampleForeign = doc.exampleForeign,
                exampleCs = doc.exampleCs,
                level = CefrLevel.fromCode(doc.level),
                category = doc.category,
                colloquial = doc.colloquial,
                customDeck = true,
                repetitions = doc.repetitions.toInt(),
                intervalDays = doc.intervalDays.toInt(),
                easeFactor = doc.easeFactor,
                nextReviewMillis = doc.nextReviewMillis,
                correctCount = doc.correctCount.toInt(),
                wrongCount = doc.wrongCount.toInt(),
                lessonOrder = 99
            )
        }

        val all = customSaved + seedMerged
        val levelOrder = CefrLevel.entries
        val currentIdx = levelOrder.indexOf(currentLevel).coerceAtLeast(0)
        return all.sortedWith(
            compareBy<VocabItem> { it.lessonOrder }
                .thenBy { item ->
                    val lvlIdx = levelOrder.indexOf(item.level).coerceAtLeast(0)
                    kotlin.math.abs(lvlIdx - currentIdx)
                }
                .thenBy { if (it.repetitions == 0) 0 else 1 }
        )
    }

    private fun defaultLocalLangProgress(langCode: String) = LocalLanguageProgressEntity(
        languageCode = langCode,
        userId = localUid,
        currentLevel = CefrLevel.A1.code,
        adaptiveDifficulty = 1.0,
        xp = 0L,
        wordsMastered = 0L,
        grammarTenseScore = 0L,
        grammarArticlesScore = 0L,
        grammarPrepositionsScore = 0L,
        grammarConditionalsScore = 0L,
        grammarPhrasalScore = 0L,
        vocabScore = 0L,
        listeningScore = 0L,
        speakingScore = 0L
    )
}
