package com.example.data

import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val browserDao: BrowserDao) {

    val blockedLogs: Flow<List<BlockedLog>> = browserDao.getAllBlockedLogs()
    val customBlockedWords: Flow<List<CustomBlockedWord>> = browserDao.getAllCustomBlockedWords()
    val historyItems: Flow<List<HistoryItem>> = browserDao.getAllHistory()
    val settingsFlow: Flow<List<Setting>> = browserDao.getAllSettingsFlow()

    suspend fun logBlockedClick(queryOrUrl: String, cause: String) {
        browserDao.insertBlockedLog(BlockedLog(queryOrUrl = queryOrUrl, cause = cause))
    }

    suspend fun clearBlockedLogs() {
        browserDao.clearBlockedLogs()
    }

    suspend fun addCustomBlockedWord(word: String) {
        if (word.isNotBlank()) {
            browserDao.insertCustomBlockedWord(CustomBlockedWord(word = word.trim().lowercase()))
        }
    }

    suspend fun removeCustomBlockedWord(word: CustomBlockedWord) {
        browserDao.deleteCustomBlockedWord(word)
    }

    suspend fun addHistoryItem(title: String, url: String) {
        browserDao.insertHistoryItem(HistoryItem(title = title, url = url))
    }

    suspend fun deleteHistoryItem(id: Long) {
        browserDao.deleteHistoryItem(id)
    }

    suspend fun clearHistory() {
        browserDao.clearHistory()
    }

    suspend fun getSetting(key: String): String? {
        return browserDao.getSettingByKey(key)?.value
    }

    suspend fun saveSetting(key: String, value: String) {
        browserDao.insertSetting(Setting(key = key, value = value))
    }

    suspend fun getAllSettings(): List<Setting> {
        return browserDao.getAllSettings()
    }
}
