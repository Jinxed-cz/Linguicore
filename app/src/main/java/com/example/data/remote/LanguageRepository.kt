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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

class LanguageRepository(
    private val db: FirebaseFirestore,
    private val offlineDao: OfflineDao,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val initMutex = Mutex()
    private var initializedUid: String? = null

    private fun isLocalUid(uid: String?): Boolean =
        uid == LocalPrefsManager.LOCAL_USER_ID ||
            (LocalPrefsManager.isLocalMode.value && auth.currentUser == null)

    private fun requireActiveUid(): String {
        if (LocalPrefsManager.isLocalMode.value && auth.currentUser == null) {
            return LocalPrefsManager.LOCAL_USER_ID
        }
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Uživatel musí být přihlášen nebo v lokálním režimu.")
    }

    fun observeUserProfile(uid: String): Flow<UserProfileDoc?> = flow {
        if (isLocalUid(uid)) {
            emitAll(
                offlineDao.observeLocalProfile(LocalPrefsManager.LOCAL_USER_ID).map { entity ->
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
            )
            return@flow
        }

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
        if (isLocalUid(uid)) {
            emitAll(
                offlineDao.observeLocalLanguageProgress(LocalPrefsManager.LOCAL_USER_ID).map { list ->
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
            )
            return@flow
        }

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
        if (isLocalUid(uid)) {
            emitAll(
                offlineDao.observeAllLocalVocab().map { list ->
                    list.map {
                        VocabProgressDoc(
                            id = it.id,
                            userId = LocalPrefsManager.LOCAL_USER_ID,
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
            )
            return@flow
        }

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

    fun observeDailyActivity(uid: String, languageCode: String): Flow<List<DailyProgressPoint>> {
        val formatter = SimpleDateFormat("d. M.", Locale.getDefault())
        return offlineDao.observeDailyActivity(uid, languageCode).map { rows ->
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

    fun observeLeaderboard(uid: String): Flow<List<LeaderboardEntryDoc>> = flow {
        if (isLocalUid(uid)) {
            emitAll(
                offlineDao.observeLocalProfile(LocalPrefsManager.LOCAL_USER_ID).map { profile ->
                    if (profile == null) {
                        emptyList()
                    } else {
                        listOf(
                            LeaderboardEntryDoc(
                                id = profile.userId,
                                userId = profile.userId,
                                displayName = "${profile.displayName} (v telefonu)",
                                activeLanguage = profile.activeLanguage,
                                xp = profile.xp,
                                streakDays = profile.streakDays,
                                currentLevel = "A1",
                                wordsMastered = 0L,
                                publicVisible = true
                            )
                        )
                    }
                }
            )
            return@flow
        }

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
                    emit(emptyList())
                }
        )
    }

    fun observeOfflinePacks(): Flow<List<OfflinePackEntity>> = offlineDao.observeDownloadedPacks()

    fun observeOfflineVocab(languageCode: String): Flow<List<OfflineVocabEntity>> =
        offlineDao.observeVocabByLanguage(languageCode)

    fun observeUnitMastery(uid: String, languageCode: String): Flow<List<UnitMasteryEntity>> {
        val resolvedUid = if (isLocalUid(uid)) LocalPrefsManager.LOCAL_USER_ID else uid
        return offlineDao.observeUnitMastery(resolvedUid, languageCode)
    }

    suspend fun recordLessonOutcome(
        unit: LessonUnit,
        mistakesInRun: Int,
        completed: Boolean
    ): Result<Unit> {
        return try {
            val uid = runCatching { requireActiveUid() }.getOrElse { LocalPrefsManager.LOCAL_USER_ID }
            val resolvedUid = if (isLocalUid(uid)) LocalPrefsManager.LOCAL_USER_ID else uid
            val rowId = "${resolvedUid}_${unit.id}"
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
                    userId = resolvedUid,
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
        uid: String,
        languageCode: String,
        xpAdded: Int,
        overallPercent: Int
    ) {
        val today = System.currentTimeMillis() / 86_400_000L
        val id = "${uid}_${languageCode}_${today}"
        val existing = offlineDao.getDailyActivityById(id)
        offlineDao.upsertDailyActivity(
            DailyActivityEntity(
                id = id,
                userId = uid,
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
        var currentPath = "users"
        return try {
            val uid = requireActiveUid()
            val todayEpochDay = System.currentTimeMillis() / 86_400_000L

                if (isLocalUid(uid)) {
                    if (!forceCheck && initializedUid == uid) {
                        return Result.success(Unit)
                    }
                    val existingLocal = offlineDao.getLocalProfile(uid)
                    if (existingLocal == null) {
                        offlineDao.upsertLocalProfile(
                            LocalProfileEntity(
                                userId = uid,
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
                        val existingProg = offlineDao.getLocalLanguageProgress(uid, lang.code)
                        if (existingProg == null) {
                            offlineDao.upsertLocalLanguageProgress(
                                LocalLanguageProgressEntity(
                                    languageCode = lang.code,
                                    userId = uid,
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
                            )
                            ensureTodayActivityRecorded(uid, lang.code, xpAdded = 0, overallPercent = 0)
                        } else {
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
                            val todayId = "${uid}_${lang.code}_${todayEpochDay}"
                            if (offlineDao.getDailyActivityById(todayId) == null) {
                                ensureTodayActivityRecorded(uid, lang.code, xpAdded = 0, overallPercent = readiness.overallPercent)
                            }
                        }
                    }
                    initializedUid = uid
                    return Result.success(Unit)
                }

                if (!forceCheck && initializedUid == uid) {
                    return Result.success(Unit)
                }
                val user = auth.currentUser
                val userRef = db.collection("users").document(uid)
                currentPath = userRef.path
                val safeName = (user?.displayName?.take(60)?.ifBlank { null }) ?: "Student"
                val photo = user?.photoUrl?.toString()?.take(500)

                val snap = runCatching {
                    userRef.get(com.google.firebase.firestore.Source.SERVER).await()
                }.getOrElse { userRef.get().await() }

                val userValid = isUserDocValid(snap, uid)

                if (!userValid) {
                    if (snap.exists()) {
                        runCatching { userRef.delete().await() }
                    }
                    val preservedLang = TargetLanguage.fromCode(snap.getString("activeLanguage")).code
                    val preservedEnv = StudyEnvironment.fromCode(snap.getString("selectedEnvironment")).code
                    val preservedGender = StudyEnvironment.fromCode(preservedEnv).defaultGender.code
                    val preservedAge = TutorAgeGroup.YOUNG.code
                    val profileMap = mutableMapOf<String, Any?>(
                        "userId" to uid,
                        "displayName" to safeName,
                        "photoUrl" to photo,
                        "activeLanguage" to preservedLang,
                        "hobbies" to emptyList<String>(),
                        "xp" to (snap.getLong("xp") ?: 0L).coerceIn(0L, 10_000_000L),
                        "streakDays" to (snap.getLong("streakDays") ?: 1L).coerceIn(0L, 10_000L),
                        "dailyChallengesCompleted" to (snap.getLong("dailyChallengesCompleted") ?: 0L).coerceIn(0L, 100_000L),
                        "selectedEnvironment" to preservedEnv,
                        "tutorVoiceGender" to preservedGender,
                        "tutorAgeGroup" to preservedAge,
                        "humorEnabled" to false,
                        "soundEffectsEnabled" to (snap.getBoolean("soundEffectsEnabled") ?: true),
                        "socialShareEnabled" to false,
                        "darkModeEnabled" to (snap.getBoolean("darkModeEnabled") ?: false),
                        "onboardingCompleted" to true,
                        "lastActiveEpochDay" to todayEpochDay.coerceIn(0L, 100_000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    userRef.set(profileMap).await()
                }

                // Initialize per-language progress documents for all 5 languages independently at 0%
                for (lang in TargetLanguage.entries) {
                    val langRef = userRef.collection("languageProgress").document(lang.code)
                    currentPath = langRef.path
                    val langSnap = runCatching {
                        langRef.get(com.google.firebase.firestore.Source.SERVER).await()
                    }.getOrElse { langRef.get().await() }

                    val langValid = isLangProgressDocValid(langSnap, uid, lang.code)

                    if (!langValid) {
                        if (langSnap.exists()) {
                            runCatching { langRef.delete().await() }
                        }
                        langRef.set(defaultLangProgressMap(uid, lang.code)).await()
                        ensureTodayActivityRecorded(uid, lang.code, xpAdded = 0, overallPercent = 0)
                    } else {
                        val doc = langSnap.toObject(LanguageProgressDoc::class.java)
                        val todayId = "${uid}_${lang.code}_${todayEpochDay}"
                        if (offlineDao.getDailyActivityById(todayId) == null) {
                            val readiness = calculateReadiness(lang, doc)
                            ensureTodayActivityRecorded(uid, lang.code, xpAdded = 0, overallPercent = readiness.overallPercent)
                        }
                    }
                }

                // Ensure leaderboard entry exists and is valid
                val lbRef = db.collection("leaderboard").document(uid)
                currentPath = lbRef.path
                runCatching {
                    val lbSnap = runCatching {
                        lbRef.get(com.google.firebase.firestore.Source.SERVER).await()
                    }.getOrElse { lbRef.get().await() }

                    val lbValid = isLeaderboardDocValid(lbSnap, uid)

                    if (!lbValid) {
                        if (lbSnap.exists()) {
                            runCatching { lbRef.delete().await() }
                        }
                        lbRef.set(defaultLeaderboardMap(uid, safeName)).await()
                    }
                }

                initializedUid = uid
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isLocalUid(initializedUid)) {
                    handleFirestoreError(e, OperationType.WRITE, currentPath)
                }
                Result.failure(e)
            }
    }

    suspend fun resetAllProgress(): Result<Unit> {
        var currentPath = "users"
        return initMutex.withLock {
            try {
                val uid = requireActiveUid()
                val todayEpochDay = System.currentTimeMillis() / 86_400_000L
                initializedUid = null

                if (isLocalUid(uid)) {
                    val prevLocal = offlineDao.getLocalProfile(uid)
                    offlineDao.clearAllUserData(uid)
                    ensureUserInitializedInternal(forceCheck = true).getOrThrow()
                    if (prevLocal != null) {
                        offlineDao.getLocalProfile(uid)?.let { fresh ->
                            offlineDao.upsertLocalProfile(
                                fresh.copy(
                                    darkModeEnabled = prevLocal.darkModeEnabled,
                                    soundEffectsEnabled = prevLocal.soundEffectsEnabled
                                )
                            )
                        }
                    }
                    return@withLock Result.success(Unit)
                }

                offlineDao.clearAllUserData(uid)

                val userRef = db.collection("users").document(uid)
                val subcollections = listOf("vocabProgress", "languageProgress", "certificates")
                for (sub in subcollections) {
                    val colRef = userRef.collection(sub)
                    currentPath = colRef.path
                    val docs = colRef.get().await().documents
                    for (chunk in docs.chunked(400)) {
                        val batch = db.batch()
                        chunk.forEach { doc -> batch.delete(doc.reference) }
                        batch.commit().await()
                    }
                }

                currentPath = userRef.path
                val userSnap = userRef.get().await()
                if (isUserDocValid(userSnap, uid)) {
                    userRef.update(
                        mapOf(
                            "activeLanguage" to TargetLanguage.EN.code,
                            "xp" to 0L,
                            "streakDays" to 1L,
                            "dailyChallengesCompleted" to 0L,
                            "lastActiveEpochDay" to todayEpochDay.coerceIn(0L, 100_000L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else if (userSnap.exists()) {
                    runCatching { userRef.delete().await() }
                }

                val lbRef = db.collection("leaderboard").document(uid)
                currentPath = lbRef.path
                runCatching {
                    if (lbRef.get().await().exists()) {
                        lbRef.delete().await()
                    }
                }

                ensureUserInitializedInternal(forceCheck = true).getOrThrow()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isLocalUid(initializedUid)) {
                    handleFirestoreError(e, OperationType.WRITE, currentPath)
                }
                Result.failure(e)
            }
        }
    }

    private fun isUserDocValid(snap: DocumentSnapshot, uid: String): Boolean {
        if (!snap.exists()) return false
        val required = listOf(
            "userId", "displayName", "activeLanguage", "hobbies", "xp", "streakDays",
            "dailyChallengesCompleted", "selectedEnvironment", "tutorVoiceGender",
            "tutorAgeGroup", "humorEnabled", "soundEffectsEnabled", "socialShareEnabled",
            "darkModeEnabled", "onboardingCompleted", "lastActiveEpochDay", "createdAt", "updatedAt"
        )
        if (required.any { !snap.contains(it) }) return false
        if (snap.getTimestamp("createdAt") == null || snap.getTimestamp("updatedAt") == null) return false
        if (snap.getString("userId") != uid) return false
        val env = snap.getString("selectedEnvironment")
        val lang = snap.getString("activeLanguage")
        return env in StudyEnvironment.entries.map { it.code } &&
            lang in TargetLanguage.entries.map { it.code } &&
            !snap.getString("displayName").isNullOrBlank()
    }

    private fun isLangProgressDocValid(snap: DocumentSnapshot, uid: String, langCode: String): Boolean {
        if (!snap.exists()) return false
        val required = listOf(
            "userId", "languageCode", "currentLevel", "adaptiveDifficulty", "xp", "wordsMastered",
            "grammarTenseScore", "grammarArticlesScore", "grammarPrepositionsScore",
            "grammarConditionalsScore", "grammarPhrasalScore", "vocabScore",
            "listeningScore", "speakingScore", "createdAt", "updatedAt"
        )
        if (required.any { !snap.contains(it) }) return false
        if (snap.getTimestamp("createdAt") == null || snap.getTimestamp("updatedAt") == null) return false
        return snap.getString("userId") == uid && snap.getString("languageCode") == langCode
    }

    private fun isVocabDocValid(snap: DocumentSnapshot, uid: String): Boolean {
        if (!snap.exists()) return false
        val required = listOf(
            "userId", "languageCode", "foreignText", "czech", "phonetic", "exampleForeign",
            "exampleCs", "level", "category", "colloquial", "customDeck", "repetitions",
            "intervalDays", "easeFactor", "nextReviewMillis", "correctCount", "wrongCount",
            "createdAt", "updatedAt"
        )
        if (required.any { !snap.contains(it) }) return false
        return snap.getTimestamp("createdAt") != null && snap.getString("userId") == uid
    }

    private fun isLeaderboardDocValid(snap: DocumentSnapshot, uid: String): Boolean {
        if (!snap.exists()) return false
        val required = listOf(
            "userId", "displayName", "activeLanguage", "xp", "streakDays", "currentLevel",
            "wordsMastered", "publicVisible", "createdAt", "updatedAt"
        )
        if (required.any { !snap.contains(it) }) return false
        return snap.getTimestamp("createdAt") != null && snap.getString("userId") == uid
    }

    private fun defaultLangProgressMap(uid: String, langCode: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "languageCode" to langCode,
        "currentLevel" to CefrLevel.A1.code,
        "adaptiveDifficulty" to 1.0,
        "xp" to 0L,
        "wordsMastered" to 0L,
        "grammarTenseScore" to 0L,
        "grammarArticlesScore" to 0L,
        "grammarPrepositionsScore" to 0L,
        "grammarConditionalsScore" to 0L,
        "grammarPhrasalScore" to 0L,
        "vocabScore" to 0L,
        "listeningScore" to 0L,
        "speakingScore" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun defaultLeaderboardMap(uid: String, displayName: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName,
        "activeLanguage" to TargetLanguage.EN.code,
        "xp" to 0L,
        "streakDays" to 1L,
        "currentLevel" to CefrLevel.A1.code,
        "wordsMastered" to 0L,
        "publicVisible" to true,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    suspend fun updateProfileFields(updates: Map<String, Any>): Result<Unit> {
        var path = "users"
        return try {
            ensureUserInitialized().getOrThrow()
            val uid = requireActiveUid()
            if (isLocalUid(uid)) {
                val existing = offlineDao.getLocalProfile(uid) ?: return Result.success(Unit)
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
                return Result.success(Unit)
            }

            val ref = db.collection("users").document(uid)
            path = ref.path
            val payload = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            try {
                ref.update(payload).await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    e.code == FirebaseFirestoreException.Code.NOT_FOUND
                ) {
                    ensureUserInitialized(forceCheck = true).getOrThrow()
                    ref.update(payload).await()
                } else {
                    throw e
                }
            }
            if (updates.containsKey("activeLanguage")) {
                val lbRef = db.collection("leaderboard").document(uid)
                runCatching {
                    if (lbRef.get().await().exists()) {
                        lbRef.update(
                            mapOf(
                                "activeLanguage" to updates["activeLanguage"],
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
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
        quality: Int,
        currentProgress: LanguageProgressDoc?,
        globalXp: Long,
        globalStreak: Long
    ): Result<Unit> {
        var path = "users"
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

        suspend fun saveOfflineCardAndActivity(uid: String) {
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
            val updatedDoc = (currentProgress ?: LanguageProgressDoc(languageCode = item.languageCode)).copy(
                vocabScore = nextVocab,
                wordsMastered = prevMastered + masteredDelta,
                adaptiveDifficulty = nextDiff,
                xp = nextLangXp
            )
            val readiness = calculateReadiness(TargetLanguage.fromCode(item.languageCode), updatedDoc)
            ensureTodayActivityRecorded(uid, item.languageCode, xpGain.toInt(), readiness.overallPercent)
        }

        suspend fun executeAttempt() {
            val uid = requireActiveUid()
            if (isLocalUid(uid)) {
                saveOfflineCardAndActivity(uid)
                val existingLang = offlineDao.getLocalLanguageProgress(uid, item.languageCode)
                offlineDao.upsertLocalLanguageProgress(
                    (existingLang ?: LocalLanguageProgressEntity(
                        languageCode = item.languageCode,
                        userId = uid,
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
                    )).copy(
                        adaptiveDifficulty = nextDiff,
                        vocabScore = nextVocab,
                        wordsMastered = prevMastered + masteredDelta,
                        xp = nextLangXp
                    )
                )
                offlineDao.getLocalProfile(uid)?.let { prof ->
                    offlineDao.upsertLocalProfile(prof.copy(xp = nextGlobalXp))
                }
                return
            }

            val cardRef = db.collection("users").document(uid)
                .collection("vocabProgress").document(safeCardId)
            path = cardRef.path

            val existingSnap = cardRef.get().await()
            val fullCardPayload = mapOf(
                "userId" to uid,
                "languageCode" to item.languageCode,
                "foreignText" to item.foreignText.ifBlank { "?" }.take(120),
                "czech" to item.czech.ifBlank { "?" }.take(120),
                "phonetic" to item.phonetic.take(120),
                "exampleForeign" to item.exampleForeign.take(250),
                "exampleCs" to item.exampleCs.take(250),
                "level" to item.level.code,
                "category" to safeCategory,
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
            if (!isVocabDocValid(existingSnap, uid)) {
                if (existingSnap.exists()) {
                    runCatching { cardRef.delete().await() }
                }
                cardRef.set(fullCardPayload).await()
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

            saveOfflineCardAndActivity(uid)

            val langRef = db.collection("users").document(uid)
                .collection("languageProgress").document(item.languageCode)
            path = langRef.path

            val langSnap = langRef.get().await()
            if (!isLangProgressDocValid(langSnap, uid, item.languageCode)) {
                if (langSnap.exists()) {
                    runCatching { langRef.delete().await() }
                }
                langRef.set(
                    defaultLangProgressMap(uid, item.languageCode).toMutableMap().apply {
                        put("adaptiveDifficulty", nextDiff)
                        put("vocabScore", nextVocab)
                        put("wordsMastered", prevMastered + masteredDelta)
                        put("xp", nextLangXp)
                    }
                ).await()
            } else {
                langRef.update(
                    mapOf(
                        "adaptiveDifficulty" to nextDiff,
                        "vocabScore" to nextVocab,
                        "wordsMastered" to (prevMastered + masteredDelta),
                        "xp" to nextLangXp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "xp" to nextGlobalXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbRef = db.collection("leaderboard").document(uid)
            runCatching {
                val lbSnap = lbRef.get().await()
                if (isLeaderboardDocValid(lbSnap, uid)) {
                    lbRef.update(
                        mapOf(
                            "xp" to nextGlobalXp,
                            "streakDays" to globalStreak.coerceIn(0L, 10_000L),
                            "wordsMastered" to (prevMastered + masteredDelta).coerceIn(0L, 100_000L),
                            "currentLevel" to (currentProgress?.currentLevel ?: CefrLevel.A1.code),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    if (lbSnap.exists()) runCatching { lbRef.delete().await() }
                    val safeName = (auth.currentUser?.displayName?.take(60)?.ifBlank { null }) ?: "Student"
                    lbRef.set(
                        defaultLeaderboardMap(uid, safeName).toMutableMap().apply {
                            put("xp", nextGlobalXp)
                            put("streakDays", globalStreak.coerceIn(0L, 10_000L))
                            put("wordsMastered", (prevMastered + masteredDelta).coerceIn(0L, 100_000L))
                            put("currentLevel", currentProgress?.currentLevel ?: CefrLevel.A1.code)
                        }
                    ).await()
                }
            }
        }

        return try {
            ensureUserInitialized().getOrThrow()
            try {
                executeAttempt()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    e.code == FirebaseFirestoreException.Code.NOT_FOUND
                ) {
                    ensureUserInitialized(forceCheck = true).getOrThrow()
                    executeAttempt()
                } else {
                    throw e
                }
            }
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

        suspend fun recordDaily(uid: String) {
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
            ensureTodayActivityRecorded(uid, languageCode, xpGain.toInt(), readiness.overallPercent)
        }

        suspend fun executeAttempt() {
            val uid = requireActiveUid()
            if (isLocalUid(uid)) {
                val existingLang = offlineDao.getLocalLanguageProgress(uid, languageCode)
                offlineDao.upsertLocalLanguageProgress(
                    (existingLang ?: LocalLanguageProgressEntity(
                        languageCode = languageCode,
                        userId = uid,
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
                    )).copy(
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
                offlineDao.getLocalProfile(uid)?.let { prof ->
                    offlineDao.upsertLocalProfile(
                        prof.copy(
                            xp = nextGlobalXp,
                            dailyChallengesCompleted = prof.dailyChallengesCompleted + if (isDailyChallenge) 1L else 0L
                        )
                    )
                }
                recordDaily(uid)
                return
            }

            val langRef = db.collection("users").document(uid)
                .collection("languageProgress").document(languageCode)
            path = langRef.path

            val updates = mutableMapOf<String, Any>(
                "adaptiveDifficulty" to nextDiff,
                "xp" to nextLangXp,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (topic) {
                GrammarTopic.TENSES -> updates["grammarTenseScore"] = nextTense
                GrammarTopic.ARTICLES -> updates["grammarArticlesScore"] = nextArticles
                GrammarTopic.PREPOSITIONS -> updates["grammarPrepositionsScore"] = nextPrep
                GrammarTopic.CONDITIONALS -> updates["grammarConditionalsScore"] = nextCond
                GrammarTopic.PHRASALS -> updates["grammarPhrasalScore"] = nextPhras
                null -> {}
            }
            if (listeningDelta != 0L) updates["listeningScore"] = nextListen
            if (speakingDelta != 0L) updates["speakingScore"] = nextSpeak

            val langSnap = langRef.get().await()
            if (!isLangProgressDocValid(langSnap, uid, languageCode)) {
                if (langSnap.exists()) runCatching { langRef.delete().await() }
                langRef.set(
                    defaultLangProgressMap(uid, languageCode).toMutableMap().apply {
                        putAll(updates)
                    }
                ).await()
            } else {
                langRef.update(updates).await()
            }

            val userUpdates = mutableMapOf<String, Any>(
                "xp" to nextGlobalXp,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isDailyChallenge) {
                userUpdates["dailyChallengesCompleted"] = FieldValue.increment(1L)
            }
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(userUpdates).await()

            recordDaily(uid)

            val lbRef = db.collection("leaderboard").document(uid)
            runCatching {
                val lbSnap = lbRef.get().await()
                if (isLeaderboardDocValid(lbSnap, uid)) {
                    lbRef.update(
                        mapOf(
                            "xp" to nextGlobalXp,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }

        return try {
            ensureUserInitialized().getOrThrow()
            try {
                executeAttempt()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    e.code == FirebaseFirestoreException.Code.NOT_FOUND
                ) {
                    ensureUserInitialized(forceCheck = true).getOrThrow()
                    executeAttempt()
                } else {
                    throw e
                }
            }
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
            val uid = requireActiveUid()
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

                if (!isLocalUid(uid)) {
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
                }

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

    suspend fun completeLevelExam(
        language: TargetLanguage,
        completedLevel: CefrLevel
    ): Result<CefrLevel> {
        var path = "users"
        return try {
            ensureUserInitialized().getOrThrow()
            val uid = requireActiveUid()
            val nextLevelCode = completedLevel.nextLevel ?: completedLevel.code
            val nextCefr = CefrLevel.fromCode(nextLevelCode)

            if (isLocalUid(uid)) {
                val existing = offlineDao.getLocalLanguageProgress(uid, language.code)
                if (existing != null) {
                    offlineDao.upsertLocalLanguageProgress(existing.copy(currentLevel = nextLevelCode))
                }
                return Result.success(nextCefr)
            }

            val langRef = db.collection("users").document(uid)
                .collection("languageProgress").document(language.code)
            path = langRef.path
            if (!langRef.get().await().exists()) {
                langRef.set(
                    defaultLangProgressMap(uid, language.code).toMutableMap().apply {
                        put("currentLevel", nextLevelCode)
                    }
                ).await()
            } else {
                langRef.update(
                    mapOf(
                        "currentLevel" to nextLevelCode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(nextCefr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun applyPlacementResult(
        language: TargetLanguage,
        evaluatedLevel: CefrLevel
    ): Result<CefrLevel> {
        var path = "users"
        return try {
            ensureUserInitialized().getOrThrow()
            val uid = requireActiveUid()
            val resolvedUid = if (isLocalUid(uid)) LocalPrefsManager.LOCAL_USER_ID else uid

            if (isLocalUid(uid)) {
                val existing = offlineDao.getLocalLanguageProgress(uid, language.code)
                if (existing != null) {
                    offlineDao.upsertLocalLanguageProgress(
                        existing.copy(currentLevel = evaluatedLevel.code)
                    )
                }
            } else {
                val langRef = db.collection("users").document(uid)
                    .collection("languageProgress").document(language.code)
                path = langRef.path
                if (!langRef.get().await().exists()) {
                    langRef.set(
                        defaultLangProgressMap(uid, language.code).toMutableMap().apply {
                            put("currentLevel", evaluatedLevel.code)
                        }
                    ).await()
                } else {
                    langRef.update(
                        mapOf(
                            "currentLevel" to evaluatedLevel.code,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Mark units strictly below the evaluated CEFR level as completed so they populate Opakování (Review)
            if (evaluatedLevel.ordinal > 0) {
                val now = System.currentTimeMillis()
                CurriculumPart1.lessonUnitsForLanguage(language.code)
                    .filter { it.level.ordinal < evaluatedLevel.ordinal }
                    .forEach { unit ->
                        val rowId = "${resolvedUid}_${unit.id}"
                        val existing = offlineDao.getUnitMasteryById(rowId)
                        offlineDao.upsertUnitMastery(
                            UnitMasteryEntity(
                                id = rowId,
                                userId = resolvedUid,
                                languageCode = language.code,
                                unitId = unit.id,
                                lessonNumber = unit.lessonNumber,
                                levelCode = unit.level.code,
                                completedCount = (existing?.completedCount ?: 0).coerceAtLeast(1),
                                mistakeCount = existing?.mistakeCount ?: 0,
                                lastPracticedMillis = now
                            )
                        )
                    }
            }

            Result.success(evaluatedLevel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isLocalUid(initializedUid)) {
                handleFirestoreError(e, OperationType.WRITE, path)
            }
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
                lessonOrder = 99
            )
        }

        val all = customCloud + seedMerged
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
}
