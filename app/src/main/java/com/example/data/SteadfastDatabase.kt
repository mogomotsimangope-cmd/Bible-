package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BlockedDomainEntity::class,
        BlockedEventEntity::class,
        LockedAppEntity::class,
        RecoveryCheckInEntity::class,
        ScriptureBookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SteadfastDatabase : RoomDatabase() {
    abstract fun blockedDomainDao(): BlockedDomainDao
    abstract fun blockedEventDao(): BlockedEventDao
    abstract fun lockedAppDao(): LockedAppDao
    abstract fun recoveryCheckInDao(): RecoveryCheckInDao
    abstract fun scriptureBookmarkDao(): ScriptureBookmarkDao

    companion object {
        @Volatile
        private var INSTANCE: SteadfastDatabase? = null

        fun getInstance(context: Context): SteadfastDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SteadfastDatabase::class.java,
                    "steadfast_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        fun seedDefaultsIfNeeded(database: SteadfastDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = database.blockedDomainDao()
                if (dao.countAll() == 0) {
                    val defaults = AdultBlocklist.defaultBlockedDomains.map { (domain, category) ->
                        BlockedDomainEntity(
                            domain = domain,
                            category = category,
                            isBuiltIn = true,
                            isEnabled = true
                        )
                    }
                    dao.upsertAll(defaults)
                }
            }
        }
    }
}
