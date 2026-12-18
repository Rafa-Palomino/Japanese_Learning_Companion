package com.jpmigaku.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabularyEntryTest {
    @Test
    fun defaultsToSimpleSrsState() {
        val entry = VocabularyEntry(
            id = "1",
            japanese = "飲む",
            reading = "のむ",
            meaningEs = "beber",
            createdAt = 0L
        )

        assertEquals(1, entry.interval)
        assertEquals(2.5, entry.easeFactor, 0.0)
    }

    @Test
    fun localizedMeaningUsesEnglishFallbackWithoutFallingBackToSpanish() {
        val entry = VocabularyEntry(
            id = "1",
            japanese = "飲む",
            reading = "のむ",
            meaningEs = "beber",
            createdAt = 0L,
            meaningsByLocale = mapOf("es" to "beber", "en" to "drink")
        )

        assertEquals("beber", entry.meaningFor("es"))
        assertEquals("drink", entry.meaningFor("en"))
        assertEquals("drink", entry.meaningFor("fr"))

        val englishOnlyEntry = entry.copy(meaningsByLocale = mapOf("es" to "beber"))
        assertNull(englishOnlyEntry.meaningFor("en"))
    }

    @Test
    fun dictionaryVocabularyAcceptsEveryWrittenForm() {
        val entry = VocabularyEntry(
            id = "1427900",
            japanese = "張る / 貼る",
            reading = "はる",
            meaningEs = "pegar",
            createdAt = 0L,
            sourceProvider = "jmdict"
        )

        assertEquals(listOf("張る", "貼る"), entry.acceptableJapaneseForms())
        assertTrue(entry.acceptsJapaneseAnswer("貼る"))
        assertTrue(entry.acceptsJapaneseAnswer("張る / 貼る"))
        assertFalse(entry.acceptsJapaneseAnswer("晴る"))
    }

    @Test
    fun manualVocabularyDoesNotSplitSlashInJapaneseText() {
        val entry = VocabularyEntry(
            id = "manual",
            japanese = "入力 / 出力",
            reading = "",
            meaningEs = "entrada / salida",
            createdAt = 0L
        )

        assertEquals(listOf("入力 / 出力"), entry.acceptableJapaneseForms())
    }
}
