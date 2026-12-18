package com.jpmigaku.app.presentation.locale

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocaleResourceParityTest {
    @Test
    fun englishAndDefaultLocaleHaveTheSameNonEmptyStringResources() {
        val defaultStrings = readStringResources(File("src/main/res/values/strings.xml"))
        val englishStrings = readStringResources(File("src/main/res/values-en/strings.xml"))

        assertEquals(defaultStrings.keys, englishStrings.keys)
        assertEquals(emptySet<String>(), defaultStrings.filterValues(String::isBlank).keys)
        assertEquals(emptySet<String>(), englishStrings.filterValues(String::isBlank).keys)
    }

    @Test
    fun supportedLanguagesAreResolvedByBaseLanguageTag() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("en-US"))
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromLanguageTag("es-ES"))
    }

    @Test(expected = IllegalStateException::class)
    fun unsupportedLanguageTagsAreNotSilentlyMapped() {
        AppLanguage.fromLanguageTag("fr")
    }

    private fun readStringResources(file: File): Map<String, String> {
        require(file.isFile) { "Missing string resource file: ${file.path}" }
        val document = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(file)
        val strings = document.getElementsByTagName("string")
        return (0 until strings.length).associate { index ->
            val element = strings.item(index) as org.w3c.dom.Element
            element.getAttribute("name") to element.textContent
        }
    }
}
