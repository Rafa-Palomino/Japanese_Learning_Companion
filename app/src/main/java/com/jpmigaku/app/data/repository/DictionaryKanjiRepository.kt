package com.jpmigaku.app.data.repository

import com.jpmigaku.app.data.local.dao.DictionaryKanjiDao
import com.jpmigaku.app.data.local.entity.DictionaryKanjiEntity
import com.jpmigaku.app.domain.model.DictionaryKanji
import com.jpmigaku.app.domain.util.toKatakana
import javax.inject.Inject

interface DictionaryKanjiRepository {
    suspend fun search(query: String): List<DictionaryKanji>
    suspend fun findByCharacters(characters: Set<String>): List<DictionaryKanji>
}

class RoomDictionaryKanjiRepository @Inject constructor(
    private val dao: DictionaryKanjiDao
) : DictionaryKanjiRepository {
    override suspend fun search(query: String): List<DictionaryKanji> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isBlank()) return emptyList()

        val queries = listOf(normalizedQuery, normalizedQuery.toKatakana()).distinct()
        return queries
            .flatMap { searchQuery -> dao.search(searchQuery) }
            .distinctBy { it.character }
            .map { it.toDomain() }
    }

    override suspend fun findByCharacters(characters: Set<String>): List<DictionaryKanji> =
        characters
            .toList()
            .chunked(MAX_QUERY_CHARACTERS)
            .flatMap { dao.findByCharacters(it) }
            .map { it.toDomain() }

    private fun DictionaryKanjiEntity.toDomain(): DictionaryKanji {
        val spanish = spanishMeanings.allMeaningsOrNull()
        val english = englishMeanings.allMeaningsOrNull()
        val meaningsByLocale = buildMap {
            spanish?.let { put("es", it) }
            english?.let { put("en", it) }
        }
        return DictionaryKanji(
            character = character,
            onyomi = onyomi.withCommaSeparatedKanjiReadings(),
            kunyomi = kunyomi.withCommaSeparatedKanjiReadings(),
            meaning = spanish ?: english.orEmpty(),
            isEnglishFallback = spanish == null && english != null,
            jlptLevel = jlptLevel.orEmpty(),
            meaningsByLocale = meaningsByLocale
        )
    }

    private fun String.allMeaningsOrNull(): String? =
        split(LIST_SEPARATOR)
            .filter(String::isNotBlank)
            .distinct()
            .takeIf { it.isNotEmpty() }
            ?.joinToString(MEANING_DISPLAY_SEPARATOR)

    private companion object {
        const val LIST_SEPARATOR = "\u001F"
        const val MEANING_DISPLAY_SEPARATOR = "; "
        const val MAX_QUERY_CHARACTERS = 900
    }
}
