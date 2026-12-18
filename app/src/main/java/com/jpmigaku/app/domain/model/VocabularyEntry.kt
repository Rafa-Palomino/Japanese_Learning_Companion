package com.jpmigaku.app.domain.model

data class VocabularyEntry(
    val id: String,
    val japanese: String,
    val reading: String,
    val meaningEs: String,
    val kind: String = "VOCABULARY",
    val romaji: String = "",
    val jlptLevel: String = "",
    val deckId: String? = null,
    val createdAt: Long,
    val lastReviewed: Long? = null,
    val interval: Int = 1,
    val easeFactor: Double = 2.5,
    val reviewCount: Int = 0,
    val sourceProvider: String = "manual",
    val sourceKey: String = "",
    val sourceVersion: String = "",
    val meaningsByLocale: Map<String, String> = mapOf("es" to meaningEs)
) {
    fun acceptableJapaneseForms(): List<String> {
        if (!sourceProvider.equals("jmdict", ignoreCase = true)) return listOf(japanese)
        return japanese.split(JM_DICT_WRITTEN_FORM_DISPLAY_SEPARATOR)
            .map(String::trim)
            .filter(String::isNotEmpty)
            .ifEmpty { listOf(japanese) }
    }

    fun acceptsJapaneseAnswer(answer: String): Boolean {
        val normalizedAnswer = answer.trim()
        return normalizedAnswer == japanese || normalizedAnswer in acceptableJapaneseForms()
    }

    fun meaningFor(languageTag: String): String? {
        val language = languageTag.substringBefore('-').lowercase()
        return meaningsByLocale[languageTag]
            ?: meaningsByLocale[language]
            ?: if (language != "en") meaningsByLocale["en"] else null
    }
}
