package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

val Context.steadfastDataStore: DataStore<Preferences> by preferencesDataStore(name = "steadfast_settings")

data class UserSettingsState(
    val parentPinHash: String = "",
    val isParentModeLocked: Boolean = false,
    val ageGroup: AgeGroup = AgeGroup.ADULT_26_PLUS,
    val faithPreference: FaithPreference = FaithPreference.BOTH,
    val isVpnDesired: Boolean = false,
    val dnsFilterMode: DnsFilterMode = DnsFilterMode.CLEAN_BROWSING_ADULT,
    val keywordFilterEnabled: Boolean = true,
    val isAppLockEnabled: Boolean = false,
    val curfewEnabled: Boolean = false,
    val curfewStartHour: Int = 22,
    val curfewStartMinute: Int = 0,
    val curfewEndHour: Int = 6,
    val curfewEndMinute: Int = 30,
    val streakStartMillis: Long = System.currentTimeMillis(),
    val longestStreakDays: Int = 0,
    val notificationsEnabled: Boolean = true,
    val notifHour: Int = 8,
    val notifMinute: Int = 0,
    val eveningReminderEnabled: Boolean = true,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 0,
    val recoveryGoal: RecoveryGoal = RecoveryGoal.OVERCOMING_LUST,
    val lastDeliveredInspirationDay: Long = -1L
) {
    val hasParentPin: Boolean get() = parentPinHash.isNotEmpty()
}

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val PARENT_MODE_LOCKED = booleanPreferencesKey("parent_mode_locked")
        val AGE_GROUP = stringPreferencesKey("age_group")
        val FAITH_PREFERENCE = stringPreferencesKey("faith_preference")
        val VPN_DESIRED = booleanPreferencesKey("vpn_desired")
        val DNS_FILTER_MODE = stringPreferencesKey("dns_filter_mode")
        val KEYWORD_FILTER = booleanPreferencesKey("keyword_filter")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val CURFEW_ENABLED = booleanPreferencesKey("curfew_enabled")
        val CURFEW_START_HOUR = intPreferencesKey("curfew_start_hour")
        val CURFEW_START_MIN = intPreferencesKey("curfew_start_min")
        val CURFEW_END_HOUR = intPreferencesKey("curfew_end_hour")
        val CURFEW_END_MIN = intPreferencesKey("curfew_end_min")
        val STREAK_START_MILLIS = longPreferencesKey("streak_start_millis")
        val LONGEST_STREAK_DAYS = intPreferencesKey("longest_streak_days")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val NOTIF_HOUR = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE = intPreferencesKey("notif_minute")
        val EVENING_REMINDER_ENABLED = booleanPreferencesKey("evening_reminder_enabled")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MINUTE = intPreferencesKey("evening_minute")
        val RECOVERY_GOAL = stringPreferencesKey("recovery_goal")
        val LAST_INSPIRATION_DAY = longPreferencesKey("last_inspiration_day")
    }

    val settingsFlow: Flow<UserSettingsState> = context.steadfastDataStore.data.map { prefs ->
        val now = System.currentTimeMillis()
        UserSettingsState(
            parentPinHash = prefs[Keys.PARENT_PIN_HASH] ?: "",
            isParentModeLocked = prefs[Keys.PARENT_MODE_LOCKED] ?: false,
            ageGroup = enumValueOrDefault(prefs[Keys.AGE_GROUP], AgeGroup.ADULT_26_PLUS),
            faithPreference = enumValueOrDefault(prefs[Keys.FAITH_PREFERENCE], FaithPreference.BOTH),
            isVpnDesired = prefs[Keys.VPN_DESIRED] ?: false,
            dnsFilterMode = enumValueOrDefault(prefs[Keys.DNS_FILTER_MODE], DnsFilterMode.CLEAN_BROWSING_ADULT),
            keywordFilterEnabled = prefs[Keys.KEYWORD_FILTER] ?: true,
            isAppLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            curfewEnabled = prefs[Keys.CURFEW_ENABLED] ?: false,
            curfewStartHour = prefs[Keys.CURFEW_START_HOUR] ?: 22,
            curfewStartMinute = prefs[Keys.CURFEW_START_MIN] ?: 0,
            curfewEndHour = prefs[Keys.CURFEW_END_HOUR] ?: 6,
            curfewEndMinute = prefs[Keys.CURFEW_END_MIN] ?: 30,
            streakStartMillis = prefs[Keys.STREAK_START_MILLIS] ?: now,
            longestStreakDays = prefs[Keys.LONGEST_STREAK_DAYS] ?: 0,
            notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: true,
            notifHour = prefs[Keys.NOTIF_HOUR] ?: 8,
            notifMinute = prefs[Keys.NOTIF_MINUTE] ?: 0,
            eveningReminderEnabled = prefs[Keys.EVENING_REMINDER_ENABLED] ?: true,
            eveningHour = prefs[Keys.EVENING_HOUR] ?: 21,
            eveningMinute = prefs[Keys.EVENING_MINUTE] ?: 0,
            recoveryGoal = enumValueOrDefault(prefs[Keys.RECOVERY_GOAL], RecoveryGoal.OVERCOMING_LUST),
            lastDeliveredInspirationDay = prefs[Keys.LAST_INSPIRATION_DAY] ?: -1L
        )
    }

    suspend fun getSnapshot(): UserSettingsState = settingsFlow.first()

    suspend fun ensureStreakInitialized() {
        context.steadfastDataStore.edit { prefs ->
            if (prefs[Keys.STREAK_START_MILLIS] == null) {
                prefs[Keys.STREAK_START_MILLIS] = System.currentTimeMillis()
            }
        }
    }

    suspend fun setParentPin(rawPin: String, lockImmediately: Boolean = true) {
        val hashed = hashPin(rawPin)
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.PARENT_PIN_HASH] = hashed
            prefs[Keys.PARENT_MODE_LOCKED] = lockImmediately
        }
    }

    suspend fun setParentModeLocked(locked: Boolean) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.PARENT_MODE_LOCKED] = locked
        }
    }

    suspend fun verifyParentPin(rawPin: String): Boolean {
        val currentHash = getSnapshot().parentPinHash
        return currentHash.isNotEmpty() && currentHash == hashPin(rawPin)
    }

    suspend fun setAgeGroup(ageGroup: AgeGroup) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.AGE_GROUP] = ageGroup.name
        }
    }

    suspend fun setFaithPreference(preference: FaithPreference) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.FAITH_PREFERENCE] = preference.name
        }
    }

    suspend fun setVpnDesired(desired: Boolean) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.VPN_DESIRED] = desired
        }
    }

    suspend fun setDnsFilterMode(mode: DnsFilterMode) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.DNS_FILTER_MODE] = mode.name
        }
    }

    suspend fun setKeywordFilterEnabled(enabled: Boolean) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.KEYWORD_FILTER] = enabled
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setCurfew(enabled: Boolean, startH: Int, startM: Int, endH: Int, endM: Int) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.CURFEW_ENABLED] = enabled
            prefs[Keys.CURFEW_START_HOUR] = startH
            prefs[Keys.CURFEW_START_MIN] = startM
            prefs[Keys.CURFEW_END_HOUR] = endH
            prefs[Keys.CURFEW_END_MIN] = endM
        }
    }

    suspend fun resetStreakWithBestRecord(currentDays: Int) {
        context.steadfastDataStore.edit { prefs ->
            val best = prefs[Keys.LONGEST_STREAK_DAYS] ?: 0
            if (currentDays > best) {
                prefs[Keys.LONGEST_STREAK_DAYS] = currentDays
            }
            prefs[Keys.STREAK_START_MILLIS] = System.currentTimeMillis()
        }
    }

    suspend fun updateNotificationSchedule(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        eveningEnabled: Boolean,
        eveningHour: Int,
        eveningMinute: Int,
        goal: RecoveryGoal
    ) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.NOTIF_ENABLED] = enabled
            prefs[Keys.NOTIF_HOUR] = hour
            prefs[Keys.NOTIF_MINUTE] = minute
            prefs[Keys.EVENING_REMINDER_ENABLED] = eveningEnabled
            prefs[Keys.EVENING_HOUR] = eveningHour
            prefs[Keys.EVENING_MINUTE] = eveningMinute
            prefs[Keys.RECOVERY_GOAL] = goal.name
        }
    }

    suspend fun markInspirationDeliveredForDay(epochDay: Long) {
        context.steadfastDataStore.edit { prefs ->
            prefs[Keys.LAST_INSPIRATION_DAY] = epochDay
        }
    }

    companion object {
        fun hashPin(pin: String): String {
            val salted = "steadfast_guardian_salt_$pin"
            val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray())
            return digest.joinToString("") { "%02x".format(it) }
        }

        private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String?, default: T): T {
            if (value == null) return default
            return enumValues<T>().firstOrNull { it.name == value } ?: default
        }
    }
}
