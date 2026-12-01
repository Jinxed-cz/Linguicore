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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocab(items: List<OfflineVocabEntity>)

    @Query("DELETE FROM offline_vocab WHERE languageCode = :languageCode AND levelCode = :levelCode AND customDeck = 0")
    suspend fun deletePackVocab(languageCode: String, levelCode: String)
}

@Database(
    entities = [OfflinePackEntity::class, OfflineVocabEntity::class],
    version = 1,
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
                    "slovicko_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
