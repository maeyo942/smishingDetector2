package com.smishing.detector.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "scanned_messages")
data class ScannedMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val messageBody: String,
    val isScam: Boolean,
    val confidence: Float,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isQuarantined: Boolean = false,
    val detectedLanguage: String = "unknown",
    val contactName: String? = null
)

@Dao
interface ScannedMessageDao {

    @Query("SELECT * FROM scanned_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE isScam = 1 ORDER BY timestamp DESC")
    fun getScamMessages(): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE isScam = 0 ORDER BY timestamp DESC")
    fun getSafeMessages(): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE isQuarantined = 1 ORDER BY timestamp DESC")
    fun getQuarantinedMessages(): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE (sender LIKE '%' || :query || '%' OR messageBody LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchMessages(query: String): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE isScam = 1 AND (sender LIKE '%' || :query || '%' OR messageBody LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchScamMessages(query: String): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE isScam = 0 AND (sender LIKE '%' || :query || '%' OR messageBody LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchSafeMessages(query: String): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE isQuarantined = 1 AND (sender LIKE '%' || :query || '%' OR messageBody LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchQuarantinedMessages(query: String): Flow<List<ScannedMessage>>

    @Query("SELECT * FROM scanned_messages WHERE id = :id")
    suspend fun getById(id: Int): ScannedMessage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ScannedMessage): Long

    @Update
    suspend fun update(message: ScannedMessage)

    @Delete
    suspend fun delete(message: ScannedMessage)

    @Query("DELETE FROM scanned_messages")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM scanned_messages WHERE isScam = 1")
    fun getScamCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scanned_messages")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scanned_messages WHERE isScam = 0")
    fun getSafeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM scanned_messages WHERE isQuarantined = 1")
    fun getQuarantinedCount(): Flow<Int>

    @Query("UPDATE scanned_messages SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE scanned_messages SET isQuarantined = :quarantined WHERE id = :id")
    suspend fun updateQuarantine(id: Int, quarantined: Boolean)

    // For weekly report
    @Query("SELECT * FROM scanned_messages WHERE timestamp >= :since ORDER BY timestamp DESC")
    suspend fun getMessagesSince(since: Long): List<ScannedMessage>

    // For statistics dashboard
    @Query("SELECT COUNT(*) FROM scanned_messages WHERE isScam = 1 AND timestamp >= :since")
    suspend fun getScamCountSince(since: Long): Int

    @Query("SELECT COUNT(*) FROM scanned_messages WHERE timestamp >= :since")
    suspend fun getTotalCountSince(since: Long): Int

    @Query("SELECT COUNT(*) FROM scanned_messages WHERE isScam = 0 AND timestamp >= :since")
    suspend fun getSafeCountSince(since: Long): Int

    @Query("SELECT COUNT(*) FROM scanned_messages WHERE isQuarantined = 1 AND timestamp >= :since")
    suspend fun getQuarantinedCountSince(since: Long): Int

    @Query("SELECT detectedLanguage, COUNT(*) as count FROM scanned_messages WHERE timestamp >= :since GROUP BY detectedLanguage")
    suspend fun getLanguageBreakdownSince(since: Long): List<LanguageCount>

    // Auto-delete old messages
    @Query("DELETE FROM scanned_messages WHERE timestamp < :before")
    suspend fun deleteOlderThan(before: Long)
}

data class LanguageCount(
    val detectedLanguage: String,
    val count: Int
)

@Database(entities = [ScannedMessage::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scannedMessageDao(): ScannedMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scanned_messages ADD COLUMN isQuarantined INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE scanned_messages ADD COLUMN detectedLanguage TEXT NOT NULL DEFAULT 'unknown'")
                db.execSQL("ALTER TABLE scanned_messages ADD COLUMN contactName TEXT DEFAULT NULL")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smishing_database"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
