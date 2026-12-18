package com.jpmigaku.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class ConjugationTranslationAssetTest {
    @Test
    fun englishAssetCoversEverySupportedConjugationForm() {
        val forms = File("src/main/assets/conjugations/conjugation_forms.csv")
            .readLines(Charsets.UTF_8)
            .drop(1)
            .filter(String::isNotBlank)
            .map { line ->
                val fields = line.split(',', limit = 4)
                val wordClass = if (fields[0].startsWith("verb_")) "VERB" else "ADJECTIVE"
                wordClass to fields[2]
            }
            .toSet()
        val translations = File("src/main/assets/conjugations/conjugation_translations_en.csv")
            .readLines(Charsets.UTF_8)
            .drop(1)
            .filter(String::isNotBlank)
            .map { line ->
                val fields = line.split(',', limit = 3)
                fields[0] to fields[1]
            }
            .toSet()

        assertEquals(forms, translations)
    }
}
