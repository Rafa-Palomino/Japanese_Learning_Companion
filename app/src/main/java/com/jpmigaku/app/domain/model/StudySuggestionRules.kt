package com.jpmigaku.app.domain.model

object StudySuggestionRules {
    const val MINIMUM_CORRECT_ANSWERS = 10

    fun qualifiesVocabularyForKanjiSuggestion(record: StatisticsRecord): Boolean =
        record.correctCount >= MINIMUM_CORRECT_ANSWERS && record.accuracyRate > 0.75

    fun qualifiesKanjiForVocabularySuggestion(record: StatisticsRecord): Boolean =
        record.correctCount >= MINIMUM_CORRECT_ANSWERS && record.accuracyRate >= 0.75

    fun kanjiCharacters(text: String): Set<String> =
        text.codePoints()
            .toArray()
            .asSequence()
            .filter { Character.isIdeographic(it) }
            .map { String(Character.toChars(it)) }
            .toSet()

    fun isComposedOfKnownKanji(entry: DictionaryVocabulary, knownKanji: Set<String>): Boolean {
        val kanji = entry.writtenForms
            .ifEmpty { listOf(entry.japanese) }
            .flatMap(::kanjiCharacters)
            .toSet()
        return kanji.isNotEmpty() && kanji.all(knownKanji::contains)
    }
}
