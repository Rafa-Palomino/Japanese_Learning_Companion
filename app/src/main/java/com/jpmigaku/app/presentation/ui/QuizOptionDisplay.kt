package com.jpmigaku.app.presentation.ui

import com.jpmigaku.app.domain.model.VocabularyEntry
import com.jpmigaku.app.domain.util.toRomaji
import com.jpmigaku.app.presentation.viewmodel.QuizMode

internal fun formatQuizOption(
    option: String,
    quizMode: QuizMode,
    entries: List<VocabularyEntry>,
    showKana: Boolean,
    showRomaji: Boolean
): String {
    val expectedKind = when (quizMode) {
        QuizMode.SPANISH_TO_JAPANESE_SELECTION -> "VOCABULARY"
        QuizMode.SPANISH_TO_KANJI_SELECTION -> "KANJI"
        else -> return option
    }
    val entry = entries.firstOrNull {
        it.japanese == option && it.kind == expectedKind
    } ?: return option

    return entry.japaneseQuizDisplay(showKana, showRomaji)
}

private fun VocabularyEntry.japaneseQuizDisplay(
    showKana: Boolean,
    showRomaji: Boolean
): String = buildString {
    append(japanese)
    if (kind == "KANJI" && reading.isNotBlank()) {
        append("\n")
        append(reading)
    } else if (showKana && reading.isNotBlank()) {
        append("\nFurigana: ")
        append(reading)
    }

    val displayedRomaji = romaji.ifBlank { reading.toRomaji() }
    if (showRomaji && displayedRomaji.isNotBlank()) {
        append("\nRomaji: ")
        append(displayedRomaji)
    }
}
