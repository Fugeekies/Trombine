package io.github.fugeekies.trombine.platform

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/** The language chosen for Trombine alone, by its tag; empty to follow the phone. */
object Language {
    /** Each one is written in its own language. */
    val NAMES = mapOf("fr" to "Français", "en" to "English", "de" to "Deutsch", "it" to "Italiano", "es" to "Español")

    /** From Android 13 the system keeps the choice, and shows the same one in its own settings. */
    fun get(context: Context): String =
        if (Build.VERSION.SDK_INT >= 33) context.getSystemService(LocaleManager::class.java).applicationLocales.let { if (it.isEmpty) "" else it[0].language }
        else Settings(context).language

    /** True when the screen has to be rebuilt by hand. */
    fun set(context: Context, tag: String): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(tag)
            return false
        }
        Settings(context).language = tag
        return true
    }

    /** What to change in the resources before Android 13, or null. */
    fun override(context: Context): Configuration? {
        if (Build.VERSION.SDK_INT >= 33) return null
        val tag = Settings(context).language.ifEmpty { return null }
        // A zero scale leaves the text size of the phone alone.
        return Configuration().apply {
            fontScale = 0f
            setLocale(Locale.forLanguageTag(tag))
        }
    }

    fun wrap(context: Context): Context = override(context)?.let(context::createConfigurationContext) ?: context
}
