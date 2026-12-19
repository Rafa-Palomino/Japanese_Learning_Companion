package com.jpmigaku.app.data.repository

import com.jpmigaku.app.data.local.dao.DictionaryKanjiDao
import com.jpmigaku.app.data.local.dao.DictionaryVocabularyDao
import com.jpmigaku.app.data.local.entity.DictionaryKanjiEntity
import com.jpmigaku.app.data.local.entity.DictionaryVocabularyEntity
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryRepositoryTest {
    @Test
    fun vocabularyPreservesAllGlossesAndWrittenForms() = runBlocking {
        val repository = RoomDictionaryVocabularyRepository(
            FakeDictionaryVocabularyDao(
                DictionaryVocabularyEntity(
                    sequenceId = "1427900",
                    japanese = "張る",
                    reading = "はる",
                    romaji = "haru",
                    spanishGlosses = "pegar\u001Fponer",
                    englishGlosses = "to paste\u001Fto affix",
                    partsOfSpeech = "v5r",
                    writtenForms = "張る\u001F貼る"
                )
            )
        )

        val entry = repository.search("貼る").single()

        assertEquals("pegar; poner", entry.meaningFor("es"))
        assertEquals("to paste; to affix", entry.meaningFor("en"))
        assertEquals(listOf("張る", "貼る"), entry.writtenForms)
        assertEquals("張る / 貼る", entry.displayJapanese)
    }

    @Test
    fun kanjiPreservesEveryMeaningInBothLanguages() = runBlocking {
        val repository = RoomDictionaryKanjiRepository(
            FakeDictionaryKanjiDao(
                DictionaryKanjiEntity(
                    character = "生",
                    spanishMeanings = "vida\u001Fnacer",
                    englishMeanings = "life\u001Fbirth",
                    onyomi = "セイ",
                    kunyomi = "い.きる",
                    jlptLevel = "N5"
                )
            )
        )

        val entry = repository.search("生").single()

        assertEquals("vida; nacer", entry.meaningFor("es"))
        assertEquals("life; birth", entry.meaningFor("en"))
    }

    @Test
    fun vocabularySuggestionsUseBoundKanjiPredicates() = runBlocking {
        val dao = FakeDictionaryVocabularyDao(
            DictionaryVocabularyEntity(
                sequenceId = "1427900",
                japanese = "張る",
                reading = "はる",
                romaji = "haru",
                spanishGlosses = "pegar",
                englishGlosses = "to paste",
                partsOfSpeech = "v5r",
                writtenForms = "張る"
            )
        )

        val suggestions = RoomDictionaryVocabularyRepository(dao)
            .findContainingAnyKanji(linkedSetOf("日", "本"), limit = 10)

        assertEquals("張る", suggestions.single().japanese)
        val query = dao.lastKanjiQuery?.sql.orEmpty()
        assertTrue(query.contains("instr(japanese, ?) > 0"))
        assertTrue(query.contains("ORDER BY sequenceId LIMIT ?"))
        assertEquals(5, query.count { it == '?' })
    }
}

private class FakeDictionaryVocabularyDao(
    private val entry: DictionaryVocabularyEntity
) : DictionaryVocabularyDao {
    var lastKanjiQuery: SupportSQLiteQuery? = null

    override suspend fun insertAll(entries: List<DictionaryVocabularyEntity>) = Unit
    override suspend fun count(): Int = 1
    override suspend fun firstWrittenForms(): String = "張る\u001F貼る"
    override suspend fun deleteAll() = Unit
    override suspend fun search(query: String): List<DictionaryVocabularyEntity> = listOf(entry)
    override suspend fun findBySequenceId(sequenceId: String): DictionaryVocabularyEntity? = entry
    override suspend fun findExact(
        japanese: String,
        reading: String
    ): List<DictionaryVocabularyEntity> = listOf(entry)
    override suspend fun findContainingAnyKanji(
        query: SupportSQLiteQuery
    ): List<DictionaryVocabularyEntity> {
        lastKanjiQuery = query
        return listOf(entry)
    }
}

private class FakeDictionaryKanjiDao(
    private val entry: DictionaryKanjiEntity
) : DictionaryKanjiDao {
    override suspend fun insertAll(entries: List<DictionaryKanjiEntity>) = Unit
    override suspend fun count(): Int = 1
    override suspend fun deleteAll() = Unit
    override suspend fun findByCharacter(character: String): DictionaryKanjiEntity? = entry
    override suspend fun findByCharacters(characters: List<String>): List<DictionaryKanjiEntity> =
        listOf(entry)
    override suspend fun search(query: String): List<DictionaryKanjiEntity> = listOf(entry)
}
