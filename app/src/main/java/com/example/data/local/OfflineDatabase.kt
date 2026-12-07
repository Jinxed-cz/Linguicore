package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "offline_packs")
data class OfflinePackEntity(
    @PrimaryKey val packId: String, // e.g. "EN_A1"
    val languageCode: String,
    val levelCode: String,
    val titleCs: String,
    val wordCount: Int,
    val downloadedAtMillis: Long
)

@Entity(tableName = "offline_vocab")
data class OfflineVocabEntity(
    @PrimaryKey val id: String,
    val languageCode: String,
    val foreignText: String,
    val czech: String,
    val phonetic: String,
    val exampleForeign: String,
    val exampleCs: String,
    val levelCode: String,
    val category: String,
    val colloquial: Boolean,
    val literalMeaningNote: String,
    val customDeck: Boolean,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    val nextReviewMillis: Long,
    val correctCount: Int,
    val wrongCount: Int
)

@Entity(tableName = "local_profile")
data class LocalProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val activeLanguage: String,
    val xp: Long,
    val streakDays: Long,
    val dailyChallengesCompleted: Long,
    val selectedEnvironment: String,
    val tutorVoiceGender: String,
    val tutorAgeGroup: String,
    val soundEffectsEnabled: Boolean,
    val darkModeEnabled: Boolean,
    val lastActiveEpochDay: Long
)

@Entity(tableName = "local_language_progress")
data class LocalLanguageProgressEntity(
    @PrimaryKey val languageCode: String,
    val userId: String,
    val currentLevel: String,
    val adaptiveDifficulty: Double,
    val xp: Long,
    val wordsMastered: Long,
    val grammarTenseScore: Long,
    val grammarArticlesScore: Long,
    val grammarPrepositionsScore: Long,
    val grammarConditionalsScore: Long,
    val grammarPhrasalScore: Long,
    val vocabScore: Long,
    val listeningScore: Long,
    val speakingScore: Long
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val id: String, // "${userId}_${languageCode}_${epochDay}"
    val userId: String,
    val languageCode: String,
    val epochDay: Long,
    val xpEarned: Int,
    val overallPercent: Int
)

@Entity(tableName = "unit_mastery")
data class UnitMasteryEntity(
    @PrimaryKey val id: String, // "${userId}_${unitId}"
    val userId: String,
    val languageCode: String,
    val unitId: String,
    val lessonNumber: Int,
    val levelCode: String,
    val completedCount: Int,
    val mistakeCount: Int,
    val lastPracticedMillis: Long
)

@Dao
interface OfflineDao {
    @Query("SELECT * FROM offline_packs ORDER BY downloadedAtMillis DESC")
    fun observeDownloadedPacks(): Flow<List<OfflinePackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPack(pack: OfflinePackEntity)

    @Query("DELETE FROM offline_packs WHERE packId = :packId")
    suspend fun deletePack(packId: String)

    @Query("SELECT * FROM offline_vocab WHERE languageCode = :languageCode ORDER BY nextReviewMillis ASC")
    fun observeVocabByLanguage(languageCode: String): Flow<List<OfflineVocabEntity>>

    @Query("SELECT * FROM offline_vocab ORDER BY nextReviewMillis ASC")
    fun observeAllLocalVocab(): Flow<List<OfflineVocabEntity>>

    @Query("SELECT * FROM offline_vocab WHERE id = :id LIMIT 1")
    suspend fun getVocabById(id: String): OfflineVocabEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocab(items: List<OfflineVocabEntity>)

    @Query("DELETE FROM offline_vocab WHERE languageCode = :languageCode AND levelCode = :levelCode AND customDeck = 0")
    suspend fun deletePackVocab(languageCode: String, levelCode: String)

    // Local-only user profile & per-language progress
    @Query("SELECT * FROM local_profile WHERE userId = :userId LIMIT 1")
    fun observeLocalProfile(userId: String): Flow<LocalProfileEntity?>

    @Query("SELECT * FROM local_profile WHERE userId = :userId LIMIT 1")
    suspend fun getLocalProfile(userId: String): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalProfile(profile: LocalProfileEntity)

    @Query("SELECT * FROM local_language_progress WHERE userId = :userId")
    fun observeLocalLanguageProgress(userId: String): Flow<List<LocalLanguageProgressEntity>>

    @Query("SELECT * FROM local_language_progress WHERE userId = :userId AND languageCode = :languageCode LIMIT 1")
    suspend fun getLocalLanguageProgress(userId: String, languageCode: String): LocalLanguageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalLanguageProgress(progress: LocalLanguageProgressEntity)

    // Real date-based daily activity for charts
    @Query("SELECT * FROM daily_activity WHERE userId = :userId AND languageCode = :languageCode ORDER BY epochDay ASC")
    fun observeDailyActivity(userId: String, languageCode: String): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE id = :id LIMIT 1")
    suspend fun getDailyActivityById(id: String): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    // Per-lesson mastery & remediation tracking
    @Query("SELECT * FROM unit_mastery WHERE userId = :userId AND languageCode = :languageCode ORDER BY lessonNumber ASC")
    fun observeUnitMastery(userId: String, languageCode: String): Flow<List<UnitMasteryEntity>>

    @Query("SELECT * FROM unit_mastery WHERE id = :id LIMIT 1")
    suspend fun getUnitMasteryById(id: String): UnitMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUnitMastery(entity: UnitMasteryEntity)

    @Query("DELETE FROM offline_packs")
    suspend fun deleteAllPacks()

    @Query("DELETE FROM offline_vocab")
    suspend fun deleteAllVocab()

    @Query("DELETE FROM daily_activity WHERE userId = :userId")
    suspend fun deleteDailyActivityForUser(userId: String)

    @Query("DELETE FROM unit_mastery WHERE userId = :userId")
    suspend fun deleteUnitMasteryForUser(userId: String)

    @Query("DELETE FROM local_language_progress WHERE userId = :userId")
    suspend fun deleteLocalLanguageProgressForUser(userId: String)

    @Query("DELETE FROM local_profile WHERE userId = :userId")
    suspend fun deleteLocalProfile(userId: String)

    @Transaction
    suspend fun clearAllUserData(userId: String) {
        deleteAllPacks()
        deleteAllVocab()
        deleteDailyActivityForUser(userId)
        deleteUnitMasteryForUser(userId)
        deleteLocalLanguageProgressForUser(userId)
        deleteLocalProfile(userId)
    }
}

@Database(
    entities = [
        OfflinePackEntity::class,
        OfflineVocabEntity::class,
        LocalProfileEntity::class,
        LocalLanguageProgressEntity::class,
        DailyActivityEntity::class,
        UnitMasteryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class OfflineDatabase : RoomDatabase() {
    abstract fun offlineDao(): OfflineDao

    companion object {
        @Volatile
        private var INSTANCE: OfflineDatabase? = null

        fun getInstance(context: Context): OfflineDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OfflineDatabase::class.java,
                    "linguicore_offline.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
