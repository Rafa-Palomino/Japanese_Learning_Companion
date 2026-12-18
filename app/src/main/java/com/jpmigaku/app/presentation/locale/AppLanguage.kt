package com.jpmigaku.app.presentation.locale

enum class AppLanguage(val languageTag: String) {
    ENGLISH("en"),
    SPANISH("es");

    companion object {
        fun fromLanguageTag(languageTag: String): AppLanguage =
            values().firstOrNull {
                languageTag.substringBefore('-').equals(it.languageTag, ignoreCase = true)
            } ?: error("Unsupported app language tag: $languageTag")
    }
}
