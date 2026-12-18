package com.jpmigaku.app.domain.model

internal const val JM_DICT_WRITTEN_FORM_DISPLAY_SEPARATOR = " / "

data class DictionaryVocabulary(
    val sequenceId: String,
    val japanese: String,
    val reading: String,
    val romaji: String,
    val meaning: String,
    val isEnglishFallback: Boolean,
    val jlptLevel: String = "",
    val partsOfSpeech: List<String> = emptyList(),
    val meaningsByLocale: Map<String, String> = emptyMap(),
    val writtenForms: List<String> = listOf(japanese)
) {
    val displayJapanese: String
        get() = writtenForms.ifEmpty { listOf(japanese) }
            .joinToString(JM_DICT_WRITTEN_FORM_DISPLAY_SEPARATOR)

    fun meaningFor(languageTag: String): String? {
        val language = languageTag.substringBefore('-').lowercase()
        return meaningsByLocale[languageTag]
            ?: meaningsByLocale[language]
            ?: if (language != "en") meaningsByLocale["en"] else null
    }
}
