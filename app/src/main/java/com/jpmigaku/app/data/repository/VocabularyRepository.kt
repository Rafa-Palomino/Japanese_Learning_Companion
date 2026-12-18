package com.jpmigaku.app.data.repository

import androidx.room.withTransaction
import com.jpmigaku.app.data.local.JPMigakuDatabase
import com.jpmigaku.app.data.local.entity.CardDeckEntity
import com.jpmigaku.app.data.local.entity.DeckEntity
import com.jpmigaku.app.data.local.entity.StudyCardEntity
import com.jpmigaku.app.data.local.entity.StudyCardReviewEntity
import com.jpmigaku.app.data.local.entity.StudyCardTranslationEntity
import com.jpmigaku.app.domain.model.Deck
import com.jpmigaku.app.domain.model.StatisticsRecord
import com.jpmigaku.app.domain.model.VocabularyEntry
import javax.inject.Inject
import java.util.UUID
import java.util.Locale

/**
 * Stores study cards and their review state.
 *
 * The repository exposes the consolidated study-card model used by both
 * vocabulary and kanji quizzes.
 */
interface VocabularyRepository {
    suspend fun save(entry: VocabularyEntry)
    suspend fun saveStudyCard(
        kind: String,
        sourceProvider: String,
        sourceKey: String,
        sourceVersion: String,
        japanese: String,
        reading: String,
        meaning: String,
        deckId: String?,
        romaji: String = "",
        jlptLevel: String = "",
        sourceSnapshot: String? = null,
        deckIds: List<String> = emptyList(),
        meaningsByLocale: Map<String, String> = mapOf("es" to meaning)
    ): VocabularyEntry
    suspend fun recordReview(entry: VocabularyEntry, wasCorrect: Boolean): VocabularyEntry
    suspend fun getAll(): List<VocabularyEntry>
    suspend fun getReviewStatistics(kind: String, languageTag: String): List<StatisticsRecord>
    suspend fun getDue(
        limit: Int = 10,
        kind: String? = null,
        deckId: String? = null
    ): List<VocabularyEntry>
    suspend fun update(entry: VocabularyEntry)
    suspend fun search(query: String, limit: Int = 50): List<VocabularyEntry>
    suspend fun getByDeck(deckId: String): List<VocabularyEntry>
    suspend fun getDeckIdsForCard(cardId: String): List<String>
    suspend fun addToDecks(cardId: String, deckIds: List<String>)
    suspend fun removeFromDeck(cardId: String, deckId: String)
}

interface DeckRepository {
    suspend fun createDeck(deck: Deck): Deck
    suspend fun listDecks(): List<Deck>
    suspend fun deleteDeckIfEmpty(deckId: String): Boolean
}

class RoomVocabularyRepository @Inject constructor(private val database: JPMigakuDatabase) : VocabularyRepository, DeckRepository {
    private val cards = database.studyCardDao()
    private val translations = database.studyCardTranslationDao()
    private val decks = database.deckDao()

    override suspend fun save(entry: VocabularyEntry) {
        saveStudyCard(
            kind = entry.kind,
            provider = "manual",
            key = entry.id,
            version = "1",
            japanese = entry.japanese,
            reading = entry.reading,
            meaning = entry.meaningEs,
            deckId = entry.deckId,
            romaji = entry.romaji,
            jlptLevel = entry.jlptLevel,
            existing = entry,
            meaningsByLocale = entry.meaningsByLocale
        )
    }

    override suspend fun saveStudyCard(
        kind: String,
        sourceProvider: String,
        sourceKey: String,
        sourceVersion: String,
        japanese: String,
        reading: String,
        meaning: String,
        deckId: String?,
        romaji: String,
        jlptLevel: String,
        sourceSnapshot: String?,
        deckIds: List<String>,
        meaningsByLocale: Map<String, String>
    ): VocabularyEntry =
        saveStudyCard(
            kind = kind,
            provider = sourceProvider,
            key = sourceKey,
            version = sourceVersion,
            japanese = japanese,
            reading = reading,
            meaning = meaning,
            deckId = deckId,
            romaji = romaji,
            jlptLevel = jlptLevel,
            sourceSnapshot = sourceSnapshot,
            deckIds = deckIds,
            meaningsByLocale = meaningsByLocale
        )

    private suspend fun saveStudyCard(
        kind: String,
        provider: String,
        key: String,
        version: String,
        japanese: String,
        reading: String,
        meaning: String,
        deckId: String?,
        romaji: String = "",
        jlptLevel: String = "",
        sourceSnapshot: String? = null,
        deckIds: List<String> = emptyList(),
        existing: VocabularyEntry? = null,
        meaningsByLocale: Map<String, String> = mapOf("es" to meaning)
    ): VocabularyEntry {
        val normalizedMeaningsByLocale = buildMap {
            meaningsByLocale.forEach { (languageTag, localizedMeaning) ->
                val locale = Locale.forLanguageTag(languageTag.trim())
                val normalizedTag = locale.toLanguageTag()
                require(
                    languageTag.isNotBlank() &&
                        locale.language.isNotBlank() &&
                        normalizedTag != "und" &&
                        normalizedTag.equals(languageTag.trim(), ignoreCase = true)
                ) {
                    "Invalid BCP-47 language tag: $languageTag"
                }
                require(put(normalizedTag, localizedMeaning) == null) {
                    "Duplicate language tag after normalization: $normalizedTag"
                }
            }
        }
        val card = cards.findByIdentity(kind, provider, key)
        val id = card?.id ?: existing?.id ?: UUID.randomUUID().toString()
        val created = card?.createdAt ?: existing?.createdAt ?: System.currentTimeMillis()
        val priorReview = card?.let { cards.getReview(it.id) }
        database.withTransaction {
            val updatedCard = StudyCardEntity(
                id = id,
                kind = kind,
                sourceProvider = provider,
                sourceKey = key,
                sourceVersion = version,
                displayJapanese = japanese,
                displayReading = reading,
                displayMeaning = meaning,
                displayRomaji = romaji,
                jlptLevel = jlptLevel,
                sourceSnapshot = sourceSnapshot,
                createdAt = created,
                updatedAt = System.currentTimeMillis()
            )
            if (card == null) cards.insertCard(updatedCard) else cards.updateCard(updatedCard)
            cards.insertReview(
                priorReview ?: StudyCardReviewEntity(cardId = id)
            )
            (deckIds + listOfNotNull(deckId)).distinct().forEach {
                cards.insertDeckLink(CardDeckEntity(id, it))
            }
            translations.deleteForCard(id)
            translations.insertAll(
                normalizedMeaningsByLocale
                    .filter { (languageTag, localizedMeaning) ->
                        languageTag.isNotBlank() && localizedMeaning.isNotBlank()
                    }
                    .map { (languageTag, localizedMeaning) ->
                        StudyCardTranslationEntity(id, languageTag, localizedMeaning)
                    }
            )
        }
        return VocabularyEntry(
            id = id,
            japanese = japanese,
            reading = reading,
            meaningEs = normalizedMeaningsByLocale["es"] ?: normalizedMeaningsByLocale["en"].orEmpty(),
            kind = kind,
            romaji = romaji,
            jlptLevel = jlptLevel,
            deckId = deckId,
            createdAt = created,
            lastReviewed = priorReview?.lastReviewedAt,
            interval = priorReview?.intervalDays ?: 1,
            easeFactor = priorReview?.easeFactor ?: 2.5,
            reviewCount = priorReview?.attempts ?: 0,
            sourceProvider = provider,
            sourceKey = key,
            sourceVersion = version,
            meaningsByLocale = normalizedMeaningsByLocale
        )
    }

    override suspend fun getAll(): List<VocabularyEntry> =
        cards.getAllCards().toEntries()

    override suspend fun getReviewStatistics(
        kind: String,
        languageTag: String
    ): List<StatisticsRecord> {
        val cardRows = cards.getAllCards().filter { it.kind == kind }
        val meaningsByCard = loadTranslations(cardRows.map { it.id })
        val reviewsByCardId = cards.getReviews().associateBy { it.cardId }
        return cardRows.map { card ->
            val review = reviewsByCardId[card.id]
            val entry = card.toEntry(review, meaningsByCard[card.id].orEmpty())
            StatisticsRecord(
                id = card.id,
                label = card.displayJapanese,
                detail = entry.meaningFor(languageTag).orEmpty(),
                attempts = review?.attempts ?: 0,
                correctCount = review?.correctCount ?: 0,
                incorrectCount = review?.incorrectCount ?: 0
            )
        }
    }

    override suspend fun getDue(limit: Int, kind: String?, deckId: String?): List<VocabularyEntry> {
        if (limit <= 0) return emptyList()
        val now = System.currentTimeMillis()
        val reviewsByCard = cards.getReviews().associateBy { it.cardId }

        val selected = cards.getCardsForReview(kind, deckId)
            .mapNotNull { card ->
                val review = reviewsByCard[card.id]
                val dueAt = resolveDueAt(review)
                val urgent = review.isUrgent(now)
                if (!isCardDue(review, now, dueAt) && !urgent) return@mapNotNull null

                DueCandidate(
                    card = card,
                    review = review,
                    dueAt = dueAt,
                    urgent = urgent,
                    appearanceScore = review.appearanceScore(now)
                )
            }
            .sortedWith(
                compareByDescending<DueCandidate> { it.urgent }
                    .thenByDescending { it.appearanceScore }
                    .thenBy { it.dueAt ?: Long.MIN_VALUE }
                    .thenBy { it.card.createdAt }
                    .thenBy { it.card.id }
            )
            .take(limit)
        val meaningsByCard = loadTranslations(selected.map { it.card.id })
        return selected.map { candidate ->
            candidate.card.toEntry(candidate.review, meaningsByCard[candidate.card.id].orEmpty())
        }
    }

    override suspend fun update(entry: VocabularyEntry) {
        val review = cards.getReview(entry.id) ?: StudyCardReviewEntity(cardId = entry.id)
        cards.insertReview(
            review.copy(
                lastReviewedAt = entry.lastReviewed,
                intervalDays = entry.interval,
                easeFactor = entry.easeFactor,
                attempts = entry.reviewCount
            )
        )
    }
    override suspend fun recordReview(entry: VocabularyEntry, wasCorrect: Boolean): VocabularyEntry {
        val review = cards.getReview(entry.id) ?: StudyCardReviewEntity(cardId = entry.id)
        val now = System.currentTimeMillis()
        val scheduledInterval = if (wasCorrect) entry.interval.coerceAtLeast(1) else 1
        val updated = review.copy(
            attempts = review.attempts + 1,
            correctCount = review.correctCount + if (wasCorrect) 1 else 0,
            incorrectCount = review.incorrectCount + if (wasCorrect) 0 else 1,
            currentStreak = if (wasCorrect) review.currentStreak + 1 else 0,
            bestStreak = if (wasCorrect) {
                maxOf(review.bestStreak, review.currentStreak + 1)
            } else {
                review.bestStreak
            },
            lastCorrectAt = if (wasCorrect) now else review.lastCorrectAt,
            lastIncorrectAt = if (!wasCorrect) now else review.lastIncorrectAt,
            lastReviewedAt = now,
            intervalDays = scheduledInterval,
            easeFactor = entry.easeFactor,
            repetitions = if (wasCorrect) review.repetitions + 1 else 0,
            dueAt = now + scheduledInterval * MILLIS_PER_DAY
        )
        cards.insertReview(updated)
        return entry.copy(
            lastReviewed = updated.lastReviewedAt,
            interval = updated.intervalDays,
            easeFactor = updated.easeFactor,
            reviewCount = updated.attempts
        )
    }
    override suspend fun search(query: String, limit: Int): List<VocabularyEntry> =
        getAll()
            .filter {
                it.japanese.contains(query, true) ||
                    it.reading.contains(query, true) ||
                    it.meaningsByLocale.values.any { meaning -> meaning.contains(query, true) }
            }
            .take(limit)

    override suspend fun getByDeck(deckId: String): List<VocabularyEntry> =
        cards.getCardsByDeck(deckId).toEntries()

    override suspend fun getDeckIdsForCard(cardId: String): List<String> =
        cards.getDeckIds(cardId)

    override suspend fun addToDecks(cardId: String, deckIds: List<String>) {
        database.withTransaction {
            deckIds.distinct().forEach { deckId ->
                cards.insertDeckLink(CardDeckEntity(cardId, deckId))
            }
        }
    }

    override suspend fun removeFromDeck(cardId: String, deckId: String) {
        cards.removeDeckLink(cardId, deckId)
    }

    override suspend fun createDeck(deck: Deck): Deck {
        decks.insert(DeckEntity(deck.id, deck.name, deck.createdAt, deck.kind))
        return deck
    }

    override suspend fun listDecks(): List<Deck> =
        decks.getAll().map { Deck(it.id, it.name, it.createdAt, it.kind) }

    override suspend fun deleteDeckIfEmpty(deckId: String): Boolean {
        return database.withTransaction {
            if (cards.countCardsByDeck(deckId) != 0) {
                false
            } else {
                decks.delete(deckId)
                true
            }
        }
    }

    private suspend fun List<StudyCardEntity>.toEntries(): List<VocabularyEntry> {
        val meaningsByCard = loadTranslations(map { it.id })
        val reviewsByCard = cards.getReviews().associateBy { it.cardId }
        return map { card ->
            card.toEntry(reviewsByCard[card.id], meaningsByCard[card.id].orEmpty())
        }
    }

    private suspend fun loadTranslations(
        cardIds: List<String>
    ): Map<String, Map<String, String>> {
        if (cardIds.isEmpty()) return emptyMap()
        return translations.getForCards(cardIds)
            .groupBy(StudyCardTranslationEntity::cardId)
            .mapValues { (_, rows) -> rows.associate { it.languageTag to it.meaning } }
    }

    private suspend fun StudyCardEntity.toEntry(
        review: StudyCardReviewEntity?,
        meaningsByLocale: Map<String, String>
    ): VocabularyEntry {
        val deckId = cards.getDeckIds(id).firstOrNull()
        val localizedMeanings = meaningsByLocale.ifEmpty {
            if (sourceProvider == "manual") mapOf("es" to displayMeaning) else emptyMap()
        }
        val meaningEs = localizedMeanings["es"] ?: localizedMeanings["en"].orEmpty()
        return VocabularyEntry(
            id = id,
            japanese = displayJapanese,
            reading = if (kind == "KANJI") {
                displayReading.withCommaSeparatedKanjiReadings()
            } else {
                displayReading
            },
            meaningEs = meaningEs,
            kind = kind,
            romaji = displayRomaji,
            jlptLevel = jlptLevel,
            deckId = deckId,
            createdAt = createdAt,
            lastReviewed = review?.lastReviewedAt,
            interval = review?.intervalDays ?: 1,
            easeFactor = review?.easeFactor ?: 2.5,
            reviewCount = review?.attempts ?: 0,
            sourceProvider = sourceProvider,
            sourceKey = sourceKey,
            sourceVersion = sourceVersion,
            meaningsByLocale = localizedMeanings
        )
    }

    private fun isCardDue(review: StudyCardReviewEntity?, now: Long, dueAt: Long?): Boolean {
        if (review == null) return true
        val scheduledDueAt = dueAt ?: return true
        return scheduledDueAt <= now
    }

    /*
     * A failed card gets a short target (one day in recordReview). Keep the
     * appearance rule defensive for old/imported reviews whose dueAt may be
     * farther away: a recent failure must reappear within 72 hours.
     */
    private fun StudyCardReviewEntity?.isUrgent(now: Long): Boolean {
        if (this == null || lastIncorrectAt == null) return false
        if (lastCorrectAt != null && lastIncorrectAt <= lastCorrectAt) return false
        /*
         * The latest failure is authoritative. This also repairs imported
         * rows with a stale dueAt: they must not postpone a failed card past
         * the 72-hour target.
         */
        return lastIncorrectAt <= now + URGENT_TARGET_MILLIS
    }

    /*
     * Higher failure count and longer time since the last correct answer make
     * a card more visible; a growing current streak makes it less visible.
     * The integer weighting is deliberate and deterministic.
     */
    private fun StudyCardReviewEntity?.appearanceScore(now: Long): Long {
        if (this == null) return 0L
        val daysSinceCorrect = lastCorrectAt?.let {
            ((now - it).coerceAtLeast(0L) / MILLIS_PER_DAY)
        } ?: if (attempts == 0) 0L else (now / MILLIS_PER_DAY)
        return incorrectCount.toLong() * FAILURE_WEIGHT +
            daysSinceCorrect -
            currentStreak.toLong() * STREAK_WEIGHT
    }

    private fun resolveDueAt(review: StudyCardReviewEntity?): Long? {
        if (review == null) return null
        review.dueAt?.let { return it }
        val lastReviewed = review.lastReviewedAt ?: return null
        val intervalDays = review.intervalDays.coerceAtLeast(1)
        return lastReviewed + intervalDays * MILLIS_PER_DAY
    }

    private data class DueCandidate(
        val card: StudyCardEntity,
        val review: StudyCardReviewEntity?,
        val dueAt: Long?,
        val urgent: Boolean,
        val appearanceScore: Long
    )

    private companion object {
        const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
        const val URGENT_TARGET_MILLIS = 72L * 60L * 60L * 1000L
        const val FAILURE_WEIGHT = 3L
        const val STREAK_WEIGHT = 1L
    }
}
