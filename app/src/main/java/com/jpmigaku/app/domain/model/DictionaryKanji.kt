package com.jpmigaku.app.domain.model

data class DictionaryKanji(
    val character: String,
    val onyomi: String,
    val kunyomi: String,
    val meaning: String,
    val isEnglishFallback: Boolean,
    val jlptLevel: String = "",
    val meaningsByLocale: Map<String, String> = emptyMap()
) {
    fun meaningFor(languageTag: String): String? {
        val language = languageTag.substringBefore('-').lowercase()
        return meaningsByLocale[languageTag]
            ?: meaningsByLocale[language]
            ?: if (language != "en") meaningsByLocale["en"] else null
    }
}
