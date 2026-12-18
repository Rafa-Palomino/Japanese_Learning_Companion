package com.jpmigaku.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class DictionaryAssetImporterTest {
    @Test
    fun keepsEveryKanjiSpellingFromJmdict() {
        assertEquals(
            listOf("張る", "貼る"),
            allWrittenForms(listOf("張る", "貼る", "張る"), listOf("はる"))
        )
    }

    @Test
    fun usesEveryKanaFormWhenJmdictHasNoKanjiSpelling() {
        assertEquals(
            listOf("かな", "カナ"),
            allWrittenForms(emptyList(), listOf("かな", "カナ"))
        )
    }
}
