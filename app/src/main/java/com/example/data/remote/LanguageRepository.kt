package com.example.data.remote

import com.example.data.local.OfflineDao
import com.example.data.local.OfflinePackEntity
import com.example.data.local.OfflineVocabEntity
import com.example.data.model.CefrLevel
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
import com.example.data.model.VocabProgressDoc
import com.example.data.seed.CurriculumPart1
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.max
import kotlin.math.roundToInt

class LanguageRepository(
    private val db: FirebaseFirestore,
    private val offlineDao: OfflineDao,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Uživatel musí být přihlášen přes Google.")
    }

    fun observeUserProfile(uid: String): Flow<UserProfileDoc?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLanguageProgress(uid: String): Flow<List<LanguageProgressDoc>> = flow {
        val path = "users/$uid/languageProgress"
        emitAll(
            db.collection("users").document(uid).collection("languageProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LanguageProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeVocabProgress(uid: String): Flow<List<VocabProgressDoc>> = flow {
        val path = "users/$uid/vocabProgress"
        emitAll(
            db.collection("users").document(uid).collection("vocabProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VocabProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCertificates(uid: String): Flow<List<LevelCertificateDoc>> = flow {
        val path = "users/$uid/certificates"
        emitAll(
            db.collection("users").document(uid).collection("certificates")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LevelCertificateDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(uid: String): Flow<List<LeaderboardEntryDoc>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicVisible", true)
                .orderBy("xp", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeOfflinePacks(): Flow<List<OfflinePackEntity>> = offlineDao.observeDownloadedPacks()

    fun observeOfflineVocab(languageCode: String): Flow<List<OfflineVocabEntity>> =
        offlineDao.observeVocabByLanguage(languageCode)

    suspend fun ensureUserInitialized(): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val userRef = db.collection("users").document(uid)
            currentPath = userRef.path
            val todayEpochDay = System.currentTimeMillis() / 86_400_000L

            val snap = userRef.get().await()
            if (!snap.exists()) {
                val safeName = (user?.displayName?.take(60)?.ifBlank { null }) ?: "Student"
                val photo = user?.photoUrl?.toString()?.take(500)
                val profileMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "photoUrl" to photo,
                    "activeLanguage" to TargetLanguage.EN.code,
                    "hobbies" to emptyList<String>(),
                    "xp" to 0L,
                    "streakDays" to 1L,
                    "dailyChallengesCompleted" to 0L,
                    "selectedEnvironment" to StudyEnvironment.MINIMAL.code,
                    "tutorVoiceGender" to TutorVoiceGender.FEMALE.code,
                    "tutorAgeGroup" to TutorAgeGroup.ADULT.code,
                    "humorEnabled" to true,
                    "soundEffectsEnabled" to true,
                    "socialShareEnabled" to true,
                    "darkModeEnabled" to true,
                    "onboardingCompleted" to false,
                    "lastActiveEpochDay" to todayEpochDay,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(profileMap).await()
            }

            // Initialize per-language progress documents for all 5 languages independently
            for (lang in TargetLanguage.entries) {
                val langRef = userRef.collection("languageProgress").document(lang.code)
                currentPath = langRef.path
                val langSnap = langRef.get().await()
                if (!langSnap.exists()) {
                    langRef.set(
                        mapOf(
                            "userId" to uid,
                            "languageCode" to lang.code,
                            "currentLevel" to CefrLevel.A1.code,
                            "adaptiveDifficulty" to 1.0,
                            "xp" to 0L,
                            "wordsMastered" to 0L,
                            "grammarTenseScore" to 25L,
                            "grammarArticlesScore" to 25L,
                            "grammarPrepositionsScore" to 25L,
                            "grammarConditionalsScore" to 15L,
                            "grammarPhrasalScore" to 20L,
                            "vocabScore" to 30L,
                            "listeningScore" to 25L,
                            "speakingScore" to 25L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Ensure leaderboard entry exists
            val lbRef = db.collection("leaderboard").document(uid)
            currentPath = lbRef.path
            if (!lbRef.get().await().exists()) {
                val safeName = (user?.displayName?.take(60)?.ifBlank { null }) ?: "Student"
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "activeLanguage" to TargetLanguage.EN.code,
                        "xp" to 0L,
                        "streakDays" to 1L,
                        "currentLevel" to CefrLevel.A1.code,
                        "wordsMastered" to 0L,
                        "publicVisible" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(updates: Map<String, Any>): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            if (updates.containsKey("activeLanguage")) {
                val lbRef = db.collection("leaderboard").document(uid)
                lbRef.update(
                    mapOf(
                        "activeLanguage" to updates["activeLanguage"],
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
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
        quality: Int, // 0 = Znovu, 2 = Těžké, 4 = Dobré, 5 = Snadné
        currentProgress: LanguageProgressDoc?,
        globalXp: Long,
        globalStreak: Long
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cardRef = db.collection("users").document(uid)
                .collection("vocabProgress").document(item.id)
            path = cardRef.path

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

            val existingSnap = cardRef.get().await()
            if (!existingSnap.exists()) {
                cardRef.set(
                    mapOf(
                        "userId" to uid,
                        "languageCode" to item.languageCode,
                        "foreignText" to item.foreignText.take(120),
                        "czech" to item.czech.take(120),
                        "phonetic" to item.phonetic.take(120),
                        "exampleForeign" to item.exampleForeign.take(250),
                        "exampleCs" to item.exampleCs.take(250),
                        "level" to item.level.code,
                        "category" to item.category.take(40),
                        "colloquial" to item.colloquial,
                        "customDeck" to item.customDeck,
                        "repetitions" to newReps.toLong(),
                        "intervalDays" to newInterval.toLong(),
                        "easeFactor" to newEase,
                        "nextReviewMillis" to nextReview,
                        "correctCount" to newCorrect.toLong(),
                        "wrongCount" to newWrong.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                cardRef.update(
                    mapOf(
                        "repetitions" to newReps.toLong(),
                        "intervalDays" to newInterval.toLong(),
                        "easeFactor" to newEase,
                        "nextReviewMillis" to nextReview,
                        "correctCount" to newCorrect.toLong(),
                        "wrongCount" to newWrong.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Cache offline in Room too
            offlineDao.upsertVocab(
                listOf(
                    OfflineVocabEntity(
                        id = item.id,
                        languageCode = item.languageCode,
                        foreignText = item.foreignText,
                        czech = item.czech,
                        phonetic = item.phonetic,
                        exampleForeign = item.exampleForeign,
                        exampleCs = item.exampleCs,
                        levelCode = item.level.code,
                        category = item.category,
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

            // Update per-language adaptive difficulty and score
            val xpGain = if (isCorrect) 15L else 4L
            val langRef = db.collection("users").document(uid)
                .collection("languageProgress").document(item.languageCode)
            path = langRef.path

            val baseDiff = currentProgress?.adaptiveDifficulty ?: 1.0
            val nextDiff = (if (isCorrect) baseDiff + 0.04 else baseDiff - 0.06).coerceIn(0.6, 1.8)
            val prevVocab = currentProgress?.vocabScore ?: 30L
            val nextVocab = (prevVocab + if (isCorrect) 3L else -1L).coerceIn(0L, 100L)
            val prevMastered = currentProgress?.wordsMastered ?: 0L
            val masteredDelta = if (isCorrect && item.repetitions == 0 && newReps >= 1) 1L else 0L
            val nextLangXp = (currentProgress?.xp ?: 0L) + xpGain

            langRef.update(
                mapOf(
                    "adaptiveDifficulty" to nextDiff,
                    "vocabScore" to nextVocab,
                    "wordsMastered" to (prevMastered + masteredDelta),
                    "xp" to nextLangXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val nextGlobalXp = globalXp + xpGain
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to nextGlobalXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "xp" to nextGlobalXp,
                    "streakDays" to globalStreak,
                    "wordsMastered" to (prevMastered + masteredDelta),
                    "currentLevel" to (currentProgress?.currentLevel ?: CefrLevel.A1.code),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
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
        var path = "users"
        return try {
            val uid = requireUserId()
            val langRef = db.collection("users").document(uid)
                .collection("languageProgress").document(languageCode)
            path = langRef.path

            val xpGain = if (isCorrect) 20L else 5L
            val delta = if (isCorrect) 6L else -2L
            val baseDiff = currentProgress?.adaptiveDifficulty ?: 1.0
            val nextDiff = (if (isCorrect) baseDiff + 0.05 else baseDiff - 0.05).coerceIn(0.6, 1.8)

            val updates = mutableMapOf<String, Any>(
                "adaptiveDifficulty" to nextDiff,
                "xp" to ((currentProgress?.xp ?: 0L) + xpGain),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (topic) {
                GrammarTopic.TENSES -> updates["grammarTenseScore"] = ((currentProgress?.grammarTenseScore ?: 25L) + delta).coerceIn(0L, 100L)
                GrammarTopic.ARTICLES -> updates["grammarArticlesScore"] = ((currentProgress?.grammarArticlesScore ?: 25L) + delta).coerceIn(0L, 100L)
                GrammarTopic.PREPOSITIONS -> updates["grammarPrepositionsScore"] = ((currentProgress?.grammarPrepositionsScore ?: 25L) + delta).coerceIn(0L, 100L)
                GrammarTopic.CONDITIONALS -> updates["grammarConditionalsScore"] = ((currentProgress?.grammarConditionalsScore ?: 15L) + delta).coerceIn(0L, 100L)
                GrammarTopic.PHRASALS -> updates["grammarPhrasalScore"] = ((currentProgress?.grammarPhrasalScore ?: 20L) + delta).coerceIn(0L, 100L)
                null -> {}
            }
            if (listeningDelta != 0L) {
                updates["listeningScore"] = ((currentProgress?.listeningScore ?: 25L) + listeningDelta).coerceIn(0L, 100L)
            }
            if (speakingDelta != 0L) {
                updates["speakingScore"] = ((currentProgress?.speakingScore ?: 25L) + speakingDelta).coerceIn(0L, 100L)
            }

            langRef.update(updates).await()

            val userUpdates = mutableMapOf<String, Any>(
                "xp" to (globalXp + xpGain),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isDailyChallenge) {
                userUpdates["dailyChallengesCompleted"] = FieldValue.increment(1L)
            }
            db.collection("users").document(uid).update(userUpdates).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "xp" to (globalXp + xpGain),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun importCustomVocabList(
        languageCode: String,
        level: CefrLevel,
        rawText: String
    ): Result<Int> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
            var count = 0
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

                val ref = db.collection("users").document(uid)
                    .collection("vocabProgress").document(cardId)
                path = ref.path
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "languageCode" to languageCode,
                        "foreignText" to foreign,
                        "czech" to czech,
                        "phonetic" to "",
                        "exampleForeign" to example,
                        "exampleCs" to "",
                        "level" to level.code,
                        "category" to "Vlastní seznam",
                        "colloquial" to false,
                        "customDeck" to true,
                        "repetitions" to 0L,
                        "intervalDays" to 0L,
                        "easeFactor" to 2.5,
                        "nextReviewMillis" to 0L,
                        "correctCount" to 0L,
                        "wrongCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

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
                count++
            }
            if (offlineBatch.isNotEmpty()) {
                offlineDao.upsertVocab(offlineBatch)
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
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

    suspend fun completeLevelExamAndIssueCertificate(
        language: TargetLanguage,
        completedLevel: CefrLevel,
        scorePercent: Int,
        recipientName: String
    ): Result<LevelCertificateDoc> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val safeScore = scorePercent.coerceIn(70, 100)
            val certId = "${language.code}_${completedLevel.code}"
            val certRef = db.collection("users").document(uid)
                .collection("certificates").document(certId)
            path = certRef.path

            val code = "SLV-${language.code}-${completedLevel.code}-${(1000..9999).random()}"
            val dateLabel = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
            val safeName = recipientName.trim().ifBlank { "Student" }.take(60)

            if (!certRef.get().await().exists()) {
                certRef.set(
                    mapOf(
                        "userId" to uid,
                        "languageCode" to language.code,
                        "level" to completedLevel.code,
                        "recipientName" to safeName,
                        "scorePercent" to safeScore.toLong(),
                        "certificateCode" to code,
                        "issuedDateLabel" to dateLabel,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Advance CEFR level for this specific language!
            val nextLevelCode = completedLevel.nextLevel ?: completedLevel.code
            val langRef = db.collection("users").document(uid)
                .collection("languageProgress").document(language.code)
            path = langRef.path
            langRef.update(
                mapOf(
                    "currentLevel" to nextLevelCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                LevelCertificateDoc(
                    id = certId,
                    userId = uid,
                    languageCode = language.code,
                    level = completedLevel.code,
                    recipientName = safeName,
                    scorePercent = safeScore.toLong(),
                    certificateCode = code,
                    issuedDateLabel = dateLabel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun calculateReadiness(language: TargetLanguage, progress: LanguageProgressDoc?): LevelReadiness {
        val current = CefrLevel.fromCode(progress?.currentLevel)
        val next = current.nextLevel?.let { CefrLevel.fromCode(it) }
        if (progress == null) {
            return LevelReadiness(
                language = language,
                currentLevel = CefrLevel.A1,
                nextLevel = CefrLevel.A2,
                overallPercent = 24,
                missingRequirementsCs = listOf(
                    "Slovíčka: min. 60 % (aktuálně 30 %)",
                    "Gramatika: min. 55 % (aktuálně 21 %)",
                    "Poslech a výslovnost: min. 55 % (aktuálně 25 %)"
                ),
                examUnlocked = false
            )
        }

        val grammarAvg = ((progress.grammarTenseScore +
            progress.grammarArticlesScore +
            progress.grammarPrepositionsScore +
            progress.grammarConditionalsScore +
            progress.grammarPhrasalScore) / 5.0).roundToInt()

        val overall = ((progress.vocabScore * 0.35 +
            grammarAvg * 0.30 +
            progress.listeningScore * 0.20 +
            progress.speakingScore * 0.15)).roundToInt().coerceIn(0, 100)

        val missing = mutableListOf<String>()
        if (progress.vocabScore < 60) {
            missing.add("Slovní zásoba: potřebuješ 60 % (máš ${progress.vocabScore} %)")
        }
        if (grammarAvg < 55) {
            missing.add("Gramatika: potřebuješ 55 % (máš $grammarAvg %)")
        }
        if (progress.listeningScore < 50) {
            missing.add("Poslech: potřebuješ 50 % (máš ${progress.listeningScore} %)")
        }
        if (progress.speakingScore < 50) {
            missing.add("Mluvený projev: potřebuješ 50 % (máš ${progress.speakingScore} %)")
        }

        return LevelReadiness(
            language = language,
            currentLevel = current,
            nextLevel = next,
            overallPercent = overall,
            missingRequirementsCs = missing,
            examUnlocked = overall >= 50 || missing.size <= 1
        )
    }

    fun mergeVocabulary(
        language: TargetLanguage,
        cloudProgress: List<VocabProgressDoc>,
        offlineCache: List<OfflineVocabEntity>,
        hobbies: List<String>
    ): List<VocabItem> {
        val cloudById = cloudProgress.filter { it.languageCode == language.code }.associateBy { it.id }
        val offlineById = offlineCache.filter { it.languageCode == language.code }.associateBy { it.id }

        val seedMerged = CurriculumPart1.seedVocabulary
            .filter { it.languageCode == language.code }
            .map { seed ->
                val cloud = cloudById[seed.id]
                val off = offlineById[seed.id]
                when {
                    cloud != null -> seed.copy(
                        repetitions = cloud.repetitions.toInt(),
                        intervalDays = cloud.intervalDays.toInt(),
                        easeFactor = cloud.easeFactor,
                        nextReviewMillis = cloud.nextReviewMillis,
                        correctCount = cloud.correctCount.toInt(),
                        wrongCount = cloud.wrongCount.toInt()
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

        val customCloud = cloudById.values.filter { it.customDeck }.map { doc ->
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
                easterEggTrigger = detectEasterEgg(doc.foreignText, doc.czech)
            )
        }

        val all = customCloud + seedMerged
        return if (hobbies.isEmpty()) {
            all
        } else {
            val preferred = all.filter { it.customDeck || hobbies.contains(it.category) }
            val others = all.filterNot { it.customDeck || hobbies.contains(it.category) }
            preferred + others
        }
    }

    fun detectEasterEgg(foreign: String, czech: String): EasterEggType? {
        val combined = "$foreign $czech".lowercase()
        return when {
            combined.contains("crack") || combined.contains("prasklin") || combined.contains("riss") ||
                combined.contains("grieta") || combined.contains("fissure") || combined.contains("crepa") -> EasterEggType.CRACK
            combined.contains("explo") || combined.contains("výbuch") || combined.contains("boom") -> EasterEggType.EXPLOSION
            combined.contains("mushroom") || combined.contains("houb") || combined.contains("pilz") ||
                combined.contains("hongo") || combined.contains("champignon") || combined.contains("fungo") -> EasterEggType.MUSHROOM
            else -> null
        }
    }
}
