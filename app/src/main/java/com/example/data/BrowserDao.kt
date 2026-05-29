package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BrowserDao {

    // Blocked Logs
    @Query("SELECT * FROM blocked_logs ORDER BY timestamp DESC")
    fun getAllBlockedLogs(): Flow<List<BlockedLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedLog(log: BlockedLog)

    @Query("DELETE FROM blocked_logs")
    suspend fun clearBlockedLogs()

    // Custom Blocked Words
    @Query("SELECT * FROM custom_blocked_words ORDER BY word ASC")
    fun getAllCustomBlockedWords(): Flow<List<CustomBlockedWord>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCustomBlockedWord(word: CustomBlockedWord)

    @Delete
    suspend fun deleteCustomBlockedWord(word: CustomBlockedWord)

    // History
    @Query("SELECT * FROM history_items ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<HistoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryItem(item: HistoryItem)

    @Query("DELETE FROM history_items WHERE id = :id")
    suspend fun deleteHistoryItem(id: Long)

    @Query("DELETE FROM history_items")
    suspend fun clearHistory()

    // Key-Value Settings
    @Query("SELECT * FROM settings")
    fun getAllSettingsFlow(): Flow<List<Setting>>

    @Query("SELECT * FROM settings")
    suspend fun getAllSettings(): List<Setting>

    @Query("SELECT * FROM settings WHERE `key` = :key LIMIT 1")
    suspend fun getSettingByKey(key: String): Setting?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: Setting)
}
