package io.github.fugeekies.trombine.platform

import android.content.Context
import java.time.LocalDate

/** The choices of the settings screen and the last day the reminders ran. */
class Settings(context: Context) {
    private val store = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var reminders: Boolean
        get() = store.getBoolean("reminders", false)
        set(value) = store.edit().putBoolean("reminders", value).apply()

    var lock: Boolean
        get() = store.getBoolean("lock", false)
        set(value) = store.edit().putBoolean("lock", value).apply()

    /** Sheets in folders rather than in tabs. */
    var folders: Boolean
        get() = store.getBoolean("folders", false)
        set(value) = store.edit().putBoolean("folders", value).apply()

    /** Only used before Android 13, see [Language]. */
    var language: String
        get() = store.getString("language", null).orEmpty()
        set(value) = store.edit().putString("language", value).apply()

    var lastReminderCheck: LocalDate?
        get() = store.getLong("last-reminder-check", Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }?.let(LocalDate::ofEpochDay)
        set(value) = store.edit().apply { if (value == null) remove("last-reminder-check") else putLong("last-reminder-check", value.toEpochDay()) }.apply()
}
