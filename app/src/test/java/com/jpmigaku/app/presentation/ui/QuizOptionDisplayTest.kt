package com.jpmigaku.app.presentation.ui

import com.jpmigaku.app.domain.model.VocabularyEntry
import com.jpmigaku.app.presentation.viewmodel.QuizMode
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizOptionDisplayTest {
    @Test
    fun vocabularyQuizUsesVocabularyMetadataWhenKanjiSharesTheAnswer() {
        val formatted = formatQuizOption(
            option = "生",
            quizMode = QuizMode.SPANISH_TO_JAPANESE_SELECTION,
            entries = listOf(kanjiEntry, vocabularyEntry),
            showKana = true,
            showRomaji = true,
            furiganaLabel = "Furigana",
            romajiLabel = "Romaji"
        )

        assertEquals("生\nFurigana: せい\nRomaji: sei", formatted)
    }

    @Test
    fun kanjiQuizUsesKanjiMetadataWhenVocabularySharesTheAnswer() {
        val formatted = formatQuizOption(
            option = "生",
            quizMode = QuizMode.SPANISH_TO_KANJI_SELECTION,
            entries = listOf(vocabularyEntry, kanjiEntry),
            showKana = true,
            showRomaji = false,
            furiganaLabel = "Furigana",
            romajiLabel = "Romaji"
        )

        assertEquals("生\nOn: セイ\nKun: い.きる", formatted)
    }

    private companion object {
        val vocabularyEntry = VocabularyEntry(
            id = "vocabulary",
            japanese = "生",
            reading = "せい",
            meaningEs = "vida",
            kind = "VOCABULARY",
            romaji = "sei",
            createdAt = 0L
        )
        val kanjiEntry = VocabularyEntry(
            id = "kanji",
            japanese = "生",
            reading = "On: セイ\nKun: い.きる",
            meaningEs = "vida",
            kind = "KANJI",
            createdAt = 0L
        )
    }
}
