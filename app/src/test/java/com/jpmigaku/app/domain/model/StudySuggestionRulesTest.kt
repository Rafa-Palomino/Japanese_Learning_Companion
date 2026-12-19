package com.jpmigaku.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudySuggestionRulesTest {
    @Test
    fun usesTheSpecifiedCorrectAnswerAndAccuracyBoundaries() {
        assertTrue(
            StudySuggestionRules.qualifiesVocabularyForKanjiSuggestion(
                record(correct = 16, attempts = 20)
            )
        )
        assertFalse(
            StudySuggestionRules.qualifiesVocabularyForKanjiSuggestion(
                record(correct = 15, attempts = 20)
            )
        )
        assertTrue(
            StudySuggestionRules.qualifiesKanjiForVocabularySuggestion(
                record(correct = 15, attempts = 20)
            )
        )
        assertFalse(
            StudySuggestionRules.qualifiesKanjiForVocabularySuggestion(
                record(correct = 9, attempts = 10)
            )
        )
    }

    @Test
    fun vocabularySuggestionsRequireEveryKanjiInEveryWrittenFormToBeKnown() {
        val knownKanji = setOf("日", "本", "人")

        assertTrue(
            StudySuggestionRules.isComposedOfKnownKanji(
                vocabulary(listOf("日本人")),
                knownKanji
            )
        )
        assertFalse(
            StudySuggestionRules.isComposedOfKnownKanji(
                vocabulary(listOf("日本人", "日本語")),
                knownKanji
            )
        )
        assertFalse(
            StudySuggestionRules.isComposedOfKnownKanji(
                vocabulary(listOf("ひと")),
                knownKanji
            )
        )
    }

    @Test
    fun kanjiExtractionHandlesSupplementaryCodePointsAndDeduplicates() {
        assertEquals(setOf("𠮷", "日"), StudySuggestionRules.kanjiCharacters("𠮷日𠮷"))
    }

    private fun record(correct: Int, attempts: Int) = StatisticsRecord(
        id = "entry",
        label = "語",
        attempts = attempts,
        correctCount = correct
    )

    private fun vocabulary(forms: List<String>) = DictionaryVocabulary(
        sequenceId = "1",
        japanese = forms.first(),
        reading = "",
        romaji = "",
        meaning = "",
        isEnglishFallback = false,
        writtenForms = forms
    )
}
