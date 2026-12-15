package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_domains")
data class BlockedDomainEntity(
    @PrimaryKey val domain: String,
    val category: String,
    val isBuiltIn: Boolean,
    val isEnabled: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_events")
data class BlockedEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val target: String,
    val eventType: String, // "DNS_BLOCKED" or "APP_LOCKED"
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "locked_apps")
data class LockedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String,
    val isLocked: Boolean = true,
    val lockMode: String = "PIN" // "PIN" or "PAUSE_SCRIPTURE"
)

@Entity(tableName = "recovery_checkins")
data class RecoveryCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val status: String, // CheckInStatus.name
    val triggerNote: String,
    val journalNote: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "scripture_bookmarks")
data class ScriptureBookmarkEntity(
    @PrimaryKey val passageId: String,
    val savedAt: Long = System.currentTimeMillis()
)
