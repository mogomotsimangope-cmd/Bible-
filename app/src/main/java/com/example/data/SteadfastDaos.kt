package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedDomainDao {
    @Query("SELECT * FROM blocked_domains ORDER BY isBuiltIn ASC, domain ASC")
    fun observeAll(): Flow<List<BlockedDomainEntity>>

    @Query("SELECT domain FROM blocked_domains WHERE isEnabled = 1")
    suspend fun getEnabledDomainsSync(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(domains: List<BlockedDomainEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(domain: BlockedDomainEntity)

    @Query("UPDATE blocked_domains SET isEnabled = :enabled WHERE domain = :domain")
    suspend fun setEnabled(domain: String, enabled: Boolean)

    @Query("DELETE FROM blocked_domains WHERE domain = :domain AND isBuiltIn = 0")
    suspend fun deleteCustom(domain: String)

    @Query("SELECT COUNT(*) FROM blocked_domains")
    suspend fun countAll(): Int
}

@Dao
interface BlockedEventDao {
    @Query("SELECT * FROM blocked_events ORDER BY timestamp DESC LIMIT 50")
    fun observeRecentEvents(): Flow<List<BlockedEventEntity>>

    @Query("SELECT COUNT(*) FROM blocked_events WHERE timestamp >= :sinceMillis")
    fun observeCountSince(sinceMillis: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: BlockedEventEntity)

    @Query("DELETE FROM blocked_events")
    suspend fun clearAll()
}

@Dao
interface LockedAppDao {
    @Query("SELECT * FROM locked_apps ORDER BY appName ASC")
    fun observeAll(): Flow<List<LockedAppEntity>>

    @Query("SELECT packageName FROM locked_apps WHERE isLocked = 1")
    suspend fun getLockedPackageNamesSync(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(app: LockedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<LockedAppEntity>)

    @Query("UPDATE locked_apps SET isLocked = :locked WHERE packageName = :packageName")
    suspend fun setLocked(packageName: String, locked: Boolean)
}

@Dao
interface RecoveryCheckInDao {
    @Query("SELECT * FROM recovery_checkins ORDER BY timestamp DESC LIMIT 60")
    fun observeRecent(): Flow<List<RecoveryCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(checkIn: RecoveryCheckInEntity)
}

@Dao
interface ScriptureBookmarkDao {
    @Query("SELECT passageId FROM scripture_bookmarks")
    fun observeBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: ScriptureBookmarkEntity)

    @Query("DELETE FROM scripture_bookmarks WHERE passageId = :passageId")
    suspend fun delete(passageId: String)
}
