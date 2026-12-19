package com.example.core

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {
    const val LANG_EN = "en"
    const val LANG_ES = "es"

    fun wrapContext(base: Context, languageCode: String): Context {
        val locale = if (languageCode == LANG_ES) {
            Locale("es", "ES")
        } else {
            Locale("en", "US")
        }
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    fun defaultLanguage(): String {
        val sysLang = Locale.getDefault().language
        return if (sysLang.startsWith("es", ignoreCase = true)) LANG_ES else LANG_EN
    }
}
