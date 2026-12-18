package com.jpmigaku.app.data.repository

import com.jpmigaku.app.data.local.dao.ConjugationDao
import com.jpmigaku.app.data.local.entity.ConjugationFormTranslationEntity
import com.jpmigaku.app.data.local.entity.ConjugationReviewStatsEntity
import com.jpmigaku.app.domain.model.ConjugationFormOption
import com.jpmigaku.app.domain.model.ConjugationQuizQuestion
import com.jpmigaku.app.domain.model.GrammarClassification
import com.jpmigaku.app.domain.model.InflectionFormRule
import com.jpmigaku.app.domain.model.InflectionPatternRule
import com.jpmigaku.app.domain.model.InflectionResult
import com.jpmigaku.app.domain.model.StatisticsRecord
import com.jpmigaku.app.domain.model.VocabularyEntry
import com.jpmigaku.app.domain.util.JapaneseInflectionEngine
import javax.inject.Inject

interface ConjugationRepository {
    suspend fun getSelectionForms(languageTag: String): List<ConjugationFormOption>
    suspend fun getReviewStatistics(languageTag: String): List<StatisticsRecord>
    suspend fun isEligibleEntry(
        entry: VocabularyEntry,
        selectedFormKeys: Set<String>
    ): Boolean
    suspend fun createStudyQuestion(
        entry: VocabularyEntry,
        selectedFormKeys: Set<String>,
        languageTag: String
    ): ConjugationQuizQuestion?
    suspend fun recordReview(conjugationFormId: String, wasCorrect: Boolean)
}

class RoomConjugationRepository @Inject constructor(
    private val dao: ConjugationDao,
    private val dictionaryVocabularyRepository: DictionaryVocabularyRepository,
    private val engine: JapaneseInflectionEngine
) : ConjugationRepository {
    override suspend fun getReviewStatistics(languageTag: String): List<StatisticsRecord> {
        val patternsById = dao.getPatterns().associateBy { it.id }
        val reviewsByFormId = dao.getReviewStats().associateBy { it.conjugationFormId }
        val translationsByFormId = localizedTranslations(languageTag)
        return dao.getForms().mapNotNull { form ->
            val pattern = patternsById[form.patternId] ?: return@mapNotNull null
            val review = reviewsByFormId[form.id]
            val translation = translationsByFormId[form.id]
            StatisticsRecord(
                id = form.id,
                label = "${pattern.conjugationType} - " +
                    (translation?.displayName ?: form.displayName),
                attempts = review?.attempts ?: 0,
                correctCount = review?.correctCount ?: 0,
                incorrectCount = review?.incorrectCount ?: 0
            )
        }
    }

    override suspend fun getSelectionForms(languageTag: String): List<ConjugationFormOption> {
        val patterns = dao.getPatterns().associateBy { it.id }
        val translationsByFormId = localizedTranslations(languageTag)
        return dao.getForms()
            .mapNotNull { form ->
                val pattern = patterns[form.patternId] ?: return@mapNotNull null
                val translation = translationsByFormId[form.id]
                ConjugationFormOption(
                    selectionKey = selectionKey(pattern.wordClass, form.formKey),
                    wordClass = pattern.wordClass,
                    formKey = form.formKey,
                    displayName = translation?.displayName ?: form.displayName,
                    whenTo = translation?.whenTo ?: form.whenTo,
                    howTo = translation?.howTo ?: form.howTo
                )
            }

            .distinctBy { it.selectionKey }
            .sortedWith(compareBy({ it.wordClass }, { it.formKey }))
    }

    override suspend fun isEligibleEntry(
        entry: VocabularyEntry,
        selectedFormKeys: Set<String>
    ): Boolean {
        if (!entry.sourceProvider.equals(JMDICT_PROVIDER, ignoreCase = true)) return false
        val dictionaryEntry = dictionaryVocabularyRepository.findBySequenceId(entry.sourceKey)
            ?: return false
        return engine.resolveClassifications(dictionaryEntry.partsOfSpeech).any { classification ->
            selectedFormKeys.contains(selectionKey(classification.wordClass, DICTIONARY_FORM))
        }
    }

    override suspend fun createStudyQuestion(
        entry: VocabularyEntry,
        selectedFormKeys: Set<String>,
        languageTag: String
    ): ConjugationQuizQuestion? {
        if (!entry.sourceProvider.equals(JMDICT_PROVIDER, ignoreCase = true)) return null
        val dictionaryEntry = dictionaryVocabularyRepository.findBySequenceId(entry.sourceKey)
            ?: return null
        val classifications = engine.resolveClassifications(dictionaryEntry.partsOfSpeech)
        val classification = classifications.firstOrNull { candidate ->
            selectedFormKeys.any { it == selectionKey(candidate.wordClass, DICTIONARY_FORM) }
        } ?: return null
        val pattern = dao.getPatterns().firstOrNull {
            it.wordClass.equals(classification.wordClass, ignoreCase = true) &&
                it.conjugationType.equals(classification.type, ignoreCase = true)
        } ?: return null
        val forms = dao.getForms(pattern.id)
        val selectedForm = forms
            .filter { selectionKey(pattern.wordClass, it.formKey) in selectedFormKeys }
            .randomOrNull() ?: return null
        val selectedFormTranslation = localizedTranslations(languageTag)[selectedForm.id]
        val dictionaryForm = forms.firstOrNull { it.formKey == DICTIONARY_FORM } ?: return null
        val rules = forms.map {
            InflectionFormRule(
                formKey = it.formKey,
                sourceFormKey = it.sourceFormKey,
                endingsByPatternId = mapOf(pattern.id to it.compositionJson)
            )
        }
        val result = engine.inflect(
            dictionaryForm = dictionaryEntry.japanese,
            classification = GrammarClassification(pattern.wordClass, pattern.conjugationType, classification.sourceTag),
            formKey = selectedForm.formKey,
            patterns = listOf(
                InflectionPatternRule(
                    id = pattern.id,
                    wordClass = pattern.wordClass,
                    type = pattern.conjugationType,
                    dictionaryEnding = dictionaryForm.compositionJson,
                    sourceTag = classification.sourceTag
                )
            ),
            forms = rules
        )
        val conjugatedForms = forms.mapNotNull { form ->
            val inflection = engine.inflect(
                dictionaryForm = dictionaryEntry.japanese,
                classification = GrammarClassification(
                    pattern.wordClass,
                    pattern.conjugationType,
                    classification.sourceTag
                ),
                formKey = form.formKey,
                patterns = listOf(
                    InflectionPatternRule(
                        id = pattern.id,
                        wordClass = pattern.wordClass,
                        type = pattern.conjugationType,
                        dictionaryEnding = dictionaryForm.compositionJson,
                        sourceTag = classification.sourceTag
                    )
                ),
                forms = rules
            )
            (inflection as? InflectionResult.Success)?.text
        }.distinct()
        return (result as? InflectionResult.Success)?.let {
            ConjugationQuizQuestion(
                vocabularyEntry = entry,
                conjugatedText = it.text,
                formDisplayName = selectedFormTranslation?.displayName ?: selectedForm.displayName,
                classificationTag = classification.sourceTag,
                conjugationFormId = selectedForm.id,
                availableAnswers = conjugatedForms
            )
        }
    }

    override suspend fun recordReview(conjugationFormId: String, wasCorrect: Boolean) {
        val current = dao.getReviewStats(conjugationFormId)
        val now = System.currentTimeMillis()
        val attempts = (current?.attempts ?: 0) + 1
        val correctCount = (current?.correctCount ?: 0) + if (wasCorrect) 1 else 0
        val incorrectCount = (current?.incorrectCount ?: 0) + if (wasCorrect) 0 else 1
        val streak = if (wasCorrect) (current?.currentStreak ?: 0) + 1 else 0
        val stats = (current ?: ConjugationReviewStatsEntity(conjugationFormId)).copy(
            attempts = attempts,
            correctCount = correctCount,
            incorrectCount = incorrectCount,
            currentStreak = streak,
            bestStreak = maxOf(current?.bestStreak ?: 0, streak),
            lastCorrectAt = if (wasCorrect) now else current?.lastCorrectAt,
            lastIncorrectAt = if (!wasCorrect) now else current?.lastIncorrectAt,
            lastReviewedAt = now
        )
        if (current == null) {
            dao.insertReviewStats(stats)
        } else {
            dao.updateReviewStats(stats)
        }
    }

    private fun selectionKey(wordClass: String, formKey: String): String =
        "$wordClass:$formKey"

    private suspend fun localizedTranslations(
        languageTag: String
    ): Map<String, ConjugationFormTranslationEntity> {
        val language = languageTag.substringBefore('-').lowercase()
        val exact = dao.getFormTranslations(languageTag)
            .ifEmpty { dao.getFormTranslations(language) }
        val rows = if (exact.isNotEmpty() || language == ENGLISH_LANGUAGE_TAG) {
            exact
        } else {
            dao.getFormTranslations(ENGLISH_LANGUAGE_TAG)
        }
        return rows.associateBy { it.formId }
    }

    private companion object {
        const val DICTIONARY_FORM = "DICTIONARY"
        const val JMDICT_PROVIDER = "jmdict"
        const val ENGLISH_LANGUAGE_TAG = "en"
    }
}
