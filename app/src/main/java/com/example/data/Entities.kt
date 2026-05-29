package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_logs")
data class BlockedLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val queryOrUrl: String,
    val timestamp: Long = System.currentTimeMillis(),
    val cause: String // e.g. "Safe Shield Keyword Match", "Kids Mode Locked Link", "Islamic Haram Filter"
)

@Entity(tableName = "custom_blocked_words")
data class CustomBlockedWord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String
)

@Entity(tableName = "history_items")
data class HistoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String
)
