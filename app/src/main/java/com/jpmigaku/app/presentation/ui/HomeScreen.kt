package com.jpmigaku.app.presentation.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.activity.compose.BackHandler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import com.jpmigaku.app.domain.model.DictionaryVocabulary
import com.jpmigaku.app.domain.model.DictionaryKanji
import com.jpmigaku.app.domain.model.KanjiQuizQuestion
import com.jpmigaku.app.domain.model.JapaneseNumber
import com.jpmigaku.app.domain.model.NumberMagnitude
import com.jpmigaku.app.domain.model.VocabularyEntry
import com.jpmigaku.app.domain.model.ConjugationFormOption
import androidx.hilt.navigation.compose.hiltViewModel
import com.jpmigaku.app.R
import com.jpmigaku.app.presentation.viewmodel.HomeScreen
import com.jpmigaku.app.presentation.viewmodel.HomeViewModel
import com.jpmigaku.app.presentation.viewmodel.QuizMode
import com.jpmigaku.app.presentation.viewmodel.StudyArea
import com.jpmigaku.app.presentation.viewmodel.StatisticsTopic
import com.jpmigaku.app.presentation.locale.AppLanguage
import com.jpmigaku.app.domain.model.TopicStatisticsSummary

private val FEEDBACK_GREEN = Color(0xFF2E7D32)

private val JPMigakuColorScheme = lightColorScheme(
    primary = Color.Red,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFCDD2),
    onPrimaryContainer = Color.Black,
    inversePrimary = Color.Red,
    secondary = Color.Red,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFCDD2),
    onSecondaryContainer = Color.Black,
    tertiary = Color.Red,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFCDD2),
    onTertiaryContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color.DarkGray,
    surfaceTint = Color.Red,
    inverseSurface = Color.Black,
    inverseOnSurface = Color.White,
    error = Color.Red,
    onError = Color.White,
    errorContainer = Color(0xFFFFCDD2),
    onErrorContainer = Color.Black,
    outline = Color.Gray,
    outlineVariant = Color.LightGray,
    scrim = Color.Black
)

@Composable
fun JPMigakuApp() {
    MaterialTheme(colorScheme = JPMigakuColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.White
        ) {
            JPMigakuHomeScreen()
        }
    }
}

@Composable
private fun NumberQuizContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    number: JapaneseNumber,
    viewModel: HomeViewModel
) {
    Text(
        stringResource(R.string.quiz_title),
        color = Color.Black,
        style = MaterialTheme.typography.headlineSmall
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        stringResource(
            if (uiState.quizMode == QuizMode.NUMBERS_STUDY) {
                R.string.numbers_examples_remaining
            } else {
                R.string.numbers_questions_remaining
            },
            uiState.quizQuestionsRemaining
        ),
        color = Color.Black
    )
    Spacer(modifier = Modifier.height(12.dp))

    when (uiState.quizMode) {
        QuizMode.NUMBERS_STUDY -> {
            Text(stringResource(R.string.numbers_study_kanji, number.kanji))
            Text(stringResource(R.string.numbers_study_arabic, number.value))
            Text(stringResource(R.string.numbers_study_reading, number.readingHiragana))
            if (uiState.showRomaji) {
                Text(stringResource(R.string.numbers_study_romaji, number.romaji))
            }
            Spacer(modifier = Modifier.height(12.dp))
            RedButton(onClick = viewModel::onSubmitQuizAnswer) {
                Text(stringResource(R.string.next_button))
            }
        }

        QuizMode.NUMBERS_KANJI_TO_ARABIC_WRITTEN -> {
            Text(stringResource(R.string.numbers_prompt_arabic))
            Text(number.kanji, style = MaterialTheme.typography.headlineMedium)
            NumberWrittenAnswer(uiState, viewModel, R.string.numbers_arabic_answer_hint)
        }

        QuizMode.NUMBERS_ARABIC_TO_KANJI_SELECTION -> {
            Text(stringResource(R.string.numbers_prompt_kanji))
            Text(number.value.toString(), style = MaterialTheme.typography.headlineMedium)
            uiState.quizNumberOptions.forEach { option ->
                RedButton(onClick = { viewModel.onNumberQuizOptionSelected(option.value) }) {
                    Text(option.kanji)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        QuizMode.NUMBERS_READING_SELECTION -> {
            Text(stringResource(R.string.numbers_prompt_reading))
            Text(number.kanji, style = MaterialTheme.typography.headlineMedium)
            uiState.quizNumberOptions.forEach { option ->
                RedButton(onClick = { viewModel.onNumberQuizOptionSelected(option.value) }) {
                    Text(
                        option.readingHiragana +
                            if (uiState.showRomaji) "\n${option.romaji}" else ""
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        QuizMode.NUMBERS_READING_WRITTEN -> {
            Text(stringResource(R.string.numbers_prompt_reading))
            Text(number.kanji, style = MaterialTheme.typography.headlineMedium)
            NumberWrittenAnswer(uiState, viewModel, R.string.numbers_reading_answer_hint)
        }

        else -> Unit
    }
    Spacer(modifier = Modifier.height(8.dp))
    QuizFeedback(uiState)
}

@Composable
private fun NumberWrittenAnswer(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel,
    hintResource: Int
) {
    OutlinedTextField(
        value = uiState.quizAnswer,
        onValueChange = viewModel::onQuizAnswerChanged,
        label = { Text(stringResource(hintResource)) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(12.dp))
    RedButton(onClick = viewModel::onSubmitQuizAnswer) {
        Text(stringResource(R.string.submit_button))
    }
}

@Composable
fun JPMigakuHomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    BackHandler(enabled = uiState.screen != HomeScreen.Home) {
        viewModel.onBackClicked()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        when (uiState.screen) {
            HomeScreen.Home -> HomeContent(uiState, viewModel)
            HomeScreen.AddVocabulary -> AddVocabularyContent(uiState, viewModel)
            HomeScreen.PersonalVocabulary -> PersonalVocabularyContent(uiState, viewModel)
            HomeScreen.AddKanji -> AddKanjiContent(uiState, viewModel)
            HomeScreen.NumberSelection -> NumberSelectionContent(uiState, viewModel)
            HomeScreen.ConjugationSelection -> ConjugationSelectionContent(uiState, viewModel)
            HomeScreen.QuizMode -> QuizModeContent(uiState, viewModel)
            HomeScreen.List -> VocabularyListContent(uiState, viewModel)
            HomeScreen.Quiz -> QuizContent(uiState, viewModel)
            HomeScreen.Search -> SearchContent(uiState, viewModel)
            HomeScreen.Statistics -> StatisticsContent(uiState, viewModel)
            HomeScreen.StatisticsDetail -> StatisticsDetailContent(uiState, viewModel)
            HomeScreen.Decks -> DecksContent(uiState, viewModel)
            HomeScreen.DeckDetail -> DeckDetailContent(uiState, viewModel)
            HomeScreen.Settings -> SettingsContent(uiState, viewModel)
        }
    }
}

@Composable
private fun HomeContent(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState, viewModel: HomeViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_brand_kanji),
                color = Color.Red,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = stringResource(R.string.home_title),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        RedButton(onClick = viewModel::onSettingsClicked) {
            Text("⚙")
        }
    }
    Spacer(modifier = Modifier.height(24.dp))

    Spacer(modifier = Modifier.height(16.dp))
    StudyAreaHeader()
    Spacer(modifier = Modifier.height(4.dp))
    StudyAreaRow(
        label = stringResource(R.string.kanji_area),
        onPrevious = viewModel::onAddKanjiClicked,
        onNext = { viewModel.onQuizClicked(StudyArea.KANJI) }
    )
    Spacer(modifier = Modifier.height(8.dp))
    StudyAreaRow(
        label = stringResource(R.string.vocabulary_area),
        onPrevious = viewModel::onAddVocabularyClicked,
        onNext = { viewModel.onQuizClicked(StudyArea.VOCABULARY) }
    )
    Spacer(modifier = Modifier.height(8.dp))
    StudyAreaRow(
        label = stringResource(R.string.conjugation_area),
        onPrevious = viewModel::onConjugationSelectionClicked,
        onNext = { viewModel.onQuizClicked(StudyArea.CONJUGATION) }
    )
    Spacer(modifier = Modifier.height(8.dp))
    StudyAreaRow(
        label = stringResource(R.string.numbers_area),
        onPrevious = viewModel::onNumberSelectionClicked,
        onNext = { viewModel.onQuizClicked(StudyArea.NUMBERS) }
    )

    Spacer(modifier = Modifier.height(24.dp))
    Button(
        onClick = viewModel::onStatisticsClicked,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Red,
            contentColor = Color.White
        )
    ) {
        Text(stringResource(R.string.statistics_button))
    }
    Spacer(modifier = Modifier.height(8.dp))
    Button(
        onClick = viewModel::onManageDecksClicked,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Red, contentColor = Color.White)
    ) {
        Text(stringResource(R.string.manage_decks_button))
    }

    Spacer(modifier = Modifier.height(24.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(stringResource(R.string.home_version_credit), fontSize = 14.sp)
        Text(stringResource(R.string.home_copyright_credit), fontSize = 14.sp)
        Text(stringResource(R.string.home_jmdict_credit), fontSize = 14.sp)
        Text(stringResource(R.string.home_kanjidic_credit), fontSize = 14.sp)
        Text(stringResource(R.string.home_jlpt_credit), fontSize = 14.sp)
        Text(stringResource(R.string.home_grammar_credit), fontSize = 14.sp)
        Text(stringResource(R.string.home_software_credit), fontSize = 14.sp)
        uiState.feedback?.let { Text(it, fontSize = 14.sp) }
    }
}

@Composable
private fun StudyAreaHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HubLabel(
            text = stringResource(R.string.selection_navigation_label),
            modifier = Modifier.width(80.dp),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.weight(1f))
        HubLabel(
            text = stringResource(R.string.quiz_navigation_label),
            modifier = Modifier.width(80.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StudyAreaRow(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.width(80.dp),
            contentAlignment = Alignment.Center
        ) {
            ArrowButton(symbol = "‹", onClick = onPrevious)
        }
        HubLabel(
            text = label,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier.width(80.dp),
            contentAlignment = Alignment.Center
        ) {
            ArrowButton(symbol = "›", onClick = onNext)
        }
    }
}

@Composable
private fun HubLabel(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = modifier,
        textAlign = textAlign,
        color = Color.Black,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
private fun ArrowButton(symbol: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Red,
            contentColor = Color.White
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
private fun SearchInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .border(2.dp, Color.Red, RoundedCornerShape(6.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black),
        cursorBrush = SolidColor(Color.Red),
        singleLine = true,
        decorationBox = { innerTextField ->
            if (value.isBlank()) {
                Text(
                    text = placeholder,
                    color = Color.DarkGray,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            innerTextField()
        }
    )
}

@Composable
private fun AddKanjiContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column {
            Text(text = stringResource(R.string.add_kanji_title), style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            JlptLevelSelector(
                selectedLevel = uiState.addJlptLevel,
                onLevelSelected = viewModel::onJlptLevelChanged
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.dictionary_search_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            SearchInputField(
                value = uiState.kanjiQuery,
                onValueChange = viewModel::onKanjiQueryChanged,
                placeholder = stringResource(R.string.kanji_search_hint)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
        ) {
            val showSuggestions = uiState.kanjiQuery.isBlank()
            val kanjiEntries = if (showSuggestions) uiState.kanjiSuggestions else uiState.kanjiResults
            if (kanjiEntries.isNotEmpty()) {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .drawVerticalScrollbar(listState),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showSuggestions) {
                        item {
                            Text(
                                stringResource(R.string.suggestions_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    items(kanjiEntries, key = { it.character }) { entry ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.onDictionaryKanjiSelected(entry) }
                                .padding(vertical = 6.dp)
                        ) {
                            CheckMarkedText(
                                text = entry.character,
                                checked = entry.character in uiState.kanjiKeysInDefaultDeck,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(entry.meaningFor(uiState.appLanguage.languageTag).orEmpty())
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.20f)
        ) {
            uiState.feedback?.let { Text(it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                RedButton(onClick = viewModel::onBackClicked) {
                    Text(stringResource(R.string.back_button))
                }
            }
        }
    }
    uiState.selectedDictionaryKanji?.let { entry ->
        DictionaryKanjiDialog(uiState, entry, viewModel)
    }
}

@Composable
private fun DictionaryKanjiDialog(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    entry: DictionaryKanji,
    viewModel: HomeViewModel
) {
    AlertDialog(
        onDismissRequest = viewModel::onSelectedDictionaryKanjiDismissed,
        title = { Text(stringResource(R.string.kanji_entry_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(entry.character, style = MaterialTheme.typography.headlineSmall)
                Text("${stringResource(R.string.kanji_onyomi_label)}: ${entry.onyomi.ifBlank { "-" }}")
                Text("${stringResource(R.string.kanji_kunyomi_label)}: ${entry.kunyomi.ifBlank { "-" }}")
                Text(
                    "${stringResource(R.string.dictionary_meaning_label)}: " +
                        "${entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()}" +
                        if (entry.isEnglishFallback) {
                            " (${stringResource(R.string.dictionary_english_fallback)})"
                        } else {
                            ""
                        }
                )
                DeckManagementContent(uiState, viewModel)
            }
        },
        confirmButton = {
            RedButton(onClick = viewModel::onAddSelectedDictionaryKanji) {
                Text(stringResource(R.string.add_button))
            }
        },
        dismissButton = {
            RedButton(onClick = viewModel::onSelectedDictionaryKanjiDismissed) {
                Text(stringResource(R.string.back_button))
            }
        }
    )
}

@Composable
private fun AddVocabularyContent(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState, viewModel: HomeViewModel) {
    val context = LocalContext.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    Column(modifier = Modifier.fillMaxSize()) {
        Column {
            Text(text = stringResource(R.string.add_vocab_title), style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            JlptLevelSelector(
                selectedLevel = uiState.addJlptLevel,
                onLevelSelected = viewModel::onJlptLevelChanged
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.dictionary_search_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            SearchInputField(
                value = uiState.dictionaryQuery,
                onValueChange = viewModel::onDictionaryQueryChanged,
                placeholder = stringResource(R.string.dictionary_search_hint)
            )
            Spacer(modifier = Modifier.height(6.dp))
            RedButton(onClick = {
                val clipboardText = clipboardManager?.primaryClip?.getItemAt(0)?.text?.toString()
                viewModel.onClipboardSearchLoaded(clipboardText)
            }) {
                Text(stringResource(R.string.clipboard_button))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
        ) {
            val showSuggestions = uiState.dictionaryQuery.isBlank()
            val vocabularyEntries = if (showSuggestions) {
                uiState.dictionarySuggestions
            } else {
                uiState.dictionaryResults
            }
            if (vocabularyEntries.isNotEmpty()) {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .drawVerticalScrollbar(listState),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showSuggestions) {
                        item {
                            Text(
                                stringResource(R.string.suggestions_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    items(vocabularyEntries, key = { it.sequenceId }) { entry ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.onDictionaryVocabularySelected(entry) }
                                .padding(vertical = 6.dp)
                        ) {
                            CheckMarkedText(
                                text = entry.displayJapanese,
                                checked = entry.sequenceId in uiState.dictionaryKeysInDefaultDeck,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "${entry.reading} · " +
                                    entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.20f)
        ) {
            RedButton(onClick = viewModel::onAddManualVocabularyClicked) {
                Text(stringResource(R.string.manual_vocab_title))
            }
            uiState.feedback?.let { Text(it) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                RedButton(onClick = viewModel::onBackClicked) {
                    Text(stringResource(R.string.back_button))
                }
            }
        }
    }
    uiState.selectedDictionaryVocabulary?.let { entry ->
        DictionaryVocabularyDialog(uiState, entry, viewModel)
    }
}

private fun Modifier.drawVerticalScrollbar(state: LazyListState): Modifier =
    drawBehind {
        val totalItems = state.layoutInfo.totalItemsCount
        if (totalItems <= 0) return@drawBehind

        val viewportHeight = size.height
        val contentHeight = viewportHeight * totalItems
        val thumbHeight = (viewportHeight * viewportHeight / contentHeight)
            .coerceAtLeast(32.dp.toPx())
        val maxScroll = (contentHeight - viewportHeight).coerceAtLeast(1f)
        val scrollOffset = state.firstVisibleItemIndex * viewportHeight +
            state.firstVisibleItemScrollOffset.toFloat()
        val thumbOffset = (scrollOffset / maxScroll) * (viewportHeight - thumbHeight)

        drawRoundRect(
            color = Color.Red,
            topLeft = Offset(size.width - 6.dp.toPx(), thumbOffset),
            size = androidx.compose.ui.geometry.Size(4.dp.toPx(), thumbHeight),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
    }

@Composable
private fun DictionaryVocabularyDialog(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    entry: DictionaryVocabulary,
    viewModel: HomeViewModel
) {
    AlertDialog(
        onDismissRequest = viewModel::onSelectedDictionaryVocabularyDismissed,
        title = { Text(stringResource(R.string.dictionary_entry_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(entry.displayJapanese, style = MaterialTheme.typography.headlineSmall)
                Text("${stringResource(R.string.dictionary_reading_label)}: ${entry.reading}")
                Text("${stringResource(R.string.dictionary_romaji_label)}: ${entry.romaji}")
                Text(
                    "${stringResource(R.string.dictionary_meaning_label)}: " +
                        "${entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()}" +
                        if (entry.isEnglishFallback) {
                            " (${stringResource(R.string.dictionary_english_fallback)})"
                        } else {
                            ""
                        }
                )
                DeckManagementContent(uiState, viewModel)
            }
        },
        confirmButton = {
            RedButton(onClick = viewModel::onAddSelectedDictionaryVocabulary) {
                Text(stringResource(R.string.add_button))
            }
        },
        dismissButton = {
            RedButton(onClick = viewModel::onSelectedDictionaryVocabularyDismissed) {
                Text(stringResource(R.string.back_button))
            }
        }
    )
}

@Composable
private fun PersonalVocabularyContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Text(text = stringResource(R.string.personal_vocab_title), style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(
        value = uiState.addJapanese,
        onValueChange = viewModel::onJapaneseChanged,
        label = { Text(stringResource(R.string.field_japanese)) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = uiState.addReading,
        onValueChange = viewModel::onReadingChanged,
        label = { Text(stringResource(R.string.field_reading)) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = uiState.addMeaning,
        onValueChange = viewModel::onMeaningChanged,
        label = { Text(stringResource(R.string.field_meaning)) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = uiState.addMeaningEn,
        onValueChange = viewModel::onEnglishMeaningChanged,
        label = { Text(stringResource(R.string.field_meaning_english)) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    JlptLevelSelector(
        selectedLevel = uiState.addJlptLevel,
        onLevelSelected = viewModel::onJlptLevelChanged
    )
    Spacer(modifier = Modifier.height(12.dp))
    DeckManagementContent(uiState, viewModel)
    Spacer(modifier = Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RedButton(onClick = viewModel::onSaveVocabulary) {
            Text(stringResource(R.string.save_button))
        }
        RedButton(onClick = viewModel::onBackClicked) {
            Text(stringResource(R.string.back_button))
        }
    }
    uiState.feedback?.let { Text(it) }
}

private val JLPT_LEVELS = listOf("", "N5", "N4", "N3", "N2", "N1")

@Composable
private fun JlptLevelSelector(
    selectedLevel: String,
    onLevelSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = selectedLevel.ifBlank {
        stringResource(R.string.jlpt_any_level)
    }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${stringResource(R.string.field_jlpt_level)}: $selectedLabel")
                Text("⌄")
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            JLPT_LEVELS.forEach { level ->
                DropdownMenuItem(
                    text = {
                        Text(
                            level.ifBlank {
                                stringResource(R.string.jlpt_any_level)
                            }
                        )
                    },
                    onClick = {
                        onLevelSelected(level)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DeckManagementContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Text(text = stringResource(R.string.deck_selector_title))
    val automaticDeckName = when (uiState.screen) {
        HomeScreen.AddKanji -> "Kanji"
        HomeScreen.AddVocabulary, HomeScreen.PersonalVocabulary -> "Vocabulario"
        else -> null
    }
    val allowedKind = when (uiState.screen) {
        HomeScreen.AddKanji -> "KANJI"
        HomeScreen.AddVocabulary, HomeScreen.PersonalVocabulary -> "VOCABULARY"
        else -> null
    }
    uiState.decks
        .filter { deck -> deck.name != automaticDeckName && (allowedKind == null || deck.kind == allowedKind) }
        .forEach { deck ->
        val selected = deck.id in uiState.selectedDeckIds
        Spacer(modifier = Modifier.height(4.dp))
        RedButton(onClick = { viewModel.onDeckSelected(deck.id) }) {
            val name = displayedDeckName(deck.name, deck.kind)
            CheckMarkedText(name, checked = selected)
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = uiState.newDeckName,
        onValueChange = viewModel::onDeckNameChanged,
        label = { Text(stringResource(R.string.new_deck_hint)) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(8.dp))
    RedButton(onClick = viewModel::onCreateDeckClicked) {
        Text(stringResource(R.string.create_deck_button))
    }
}

@Composable
private fun displayedDeckName(name: String, kind: String): String = when {
    kind == "VOCABULARY" && name == "Vocabulario" ->
        stringResource(R.string.default_vocabulary_deck_name)
    kind == "KANJI" && name == "Kanji" ->
        stringResource(R.string.default_kanji_deck_name)
    else -> name
}

@Composable
private fun DecksContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Text(stringResource(R.string.manage_decks_title), style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(12.dp))
    uiState.decks.forEach { deck ->
        RedButton(onClick = { viewModel.onDeckOpened(deck.id) }) {
            Text(displayedDeckName(deck.name, deck.kind))
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
    RedButton(onClick = viewModel::onBackClicked) {
        Text(stringResource(R.string.back_button))
    }
}

@Composable
private fun DeckDetailContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    val deck = uiState.decks.firstOrNull { it.id == uiState.managedDeckId }
    Text(
        deck?.let { displayedDeckName(it.name, it.kind) }
            ?: stringResource(R.string.manage_decks_title),
        style = MaterialTheme.typography.headlineSmall
    )
    Spacer(modifier = Modifier.height(12.dp))
    RedButton(onClick = viewModel::onAddManagedDeckItemClicked) {
        Text(
            if (deck?.kind == "KANJI") {
                stringResource(R.string.add_kanji_button)
            } else {
                stringResource(R.string.add_vocab_button)
            }
        )
    }
    if (uiState.managedDeckEntries.isEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        RedButton(onClick = viewModel::onDeleteDeckClicked) {
            Text(stringResource(R.string.delete_deck_button))
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(uiState.managedDeckEntries, key = { it.id }) { entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onManagedDeckEntrySelected(entry) }
                            .padding(vertical = 6.dp)
                    ) {
                        Text(entry.japanese, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${entry.reading} · " +
                                entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()
                        )
                    }
                }
                RedButton(onClick = { viewModel.onRemoveEntryFromDeck(entry) }) {
                    Text(stringResource(R.string.remove_button))
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    RedButton(onClick = viewModel::onBackClicked) {
        Text(stringResource(R.string.back_button))
    }

    uiState.selectedManagedDeckEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = viewModel::onManagedDeckEntryDismissed,
            title = {
                Text(
                    if (entry.kind == "KANJI") {
                        stringResource(R.string.kanji_entry_title)
                    } else {
                        stringResource(R.string.dictionary_entry_title)
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(entry.japanese, style = MaterialTheme.typography.headlineSmall)
                    Text("${stringResource(R.string.dictionary_reading_label)}: ${entry.reading}")
                    if (entry.kind != "KANJI" && entry.romaji.isNotBlank()) {
                        Text("${stringResource(R.string.dictionary_romaji_label)}: ${entry.romaji}")
                    }
                    Text(
                        "${stringResource(R.string.dictionary_meaning_label)}: " +
                            entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()
                    )
                    ManagedEntryDeckSelector(uiState, entry, viewModel)
                }
            },
            confirmButton = {
                RedButton(
                    onClick = viewModel::onAddManagedDeckEntryToSelectedDecks,
                    enabled = uiState.selectedDeckIds.any { deckId ->
                        deckId !in uiState.managedEntryDeckIds &&
                            uiState.decks.any { it.id == deckId && it.kind == entry.kind }
                    }
                ) {
                    Text(stringResource(R.string.add_button))
                }
            },
            dismissButton = {
                RedButton(onClick = viewModel::onManagedDeckEntryDismissed) {
                    Text(stringResource(R.string.back_button))
                }
            }
        )
    }
}

@Composable
private fun ManagedEntryDeckSelector(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    entry: VocabularyEntry,
    viewModel: HomeViewModel
) {
    val compatibleDecks = uiState.decks.filter { it.kind == entry.kind }
    Text(stringResource(R.string.deck_add_existing_title))
    LazyColumn(
        modifier = Modifier.heightIn(max = 180.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(compatibleDecks, key = { it.id }) { deck ->
            val alreadyAdded = deck.id in uiState.managedEntryDeckIds
            val selected = deck.id in uiState.selectedDeckIds
            RedButton(
                onClick = { viewModel.onDeckSelected(deck.id) },
                enabled = !alreadyAdded
            ) {
                if (alreadyAdded) {
                    CheckMarkedText(displayedDeckName(deck.name, deck.kind), checked = true)
                } else {
                    Text(
                        displayedDeckName(deck.name, deck.kind) +
                            if (selected) " +" else ""
                    )
                }
            }
        }
    }
    OutlinedTextField(
        value = uiState.newDeckName,
        onValueChange = viewModel::onDeckNameChanged,
        label = { Text(stringResource(R.string.new_deck_hint)) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    RedButton(onClick = viewModel::onCreateDeckClicked) {
        Text(stringResource(R.string.create_deck_button))
    }
}

@Composable
private fun ConjugationSelectionContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.conjugation_selection_title),
                style = MaterialTheme.typography.headlineSmall
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.88f)
                .padding(12.dp)
        ) {
            if (uiState.conjugationForms.isEmpty()) {
                Text(stringResource(R.string.conjugation_loading))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(uiState.conjugationForms, key = { it.selectionKey }) { form ->
                        val selected = form.selectionKey in uiState.selectedConjugationFormKeys
                        RedButton(onClick = { viewModel.onConjugationFormDetails(form) }) {
                            CheckMarkedText(
                                text = "${form.wordClass.localizedDisplayName()} - ${form.displayName}",
                                checked = selected
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.12f),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.End
        ) {
            RedButton(onClick = viewModel::onBackClicked) {
                Text(stringResource(R.string.back_button))
            }
        }
    }

    uiState.selectedConjugationForm?.let { form ->
        AlertDialog(
            onDismissRequest = viewModel::onConjugationFormDetailsDismissed,
            title = { Text("${form.wordClass.localizedDisplayName()} - ${form.displayName}") },
            text = {
                Column {
                    Text(stringResource(R.string.conjugation_use_label, form.whenTo))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.conjugation_how_to_label, form.howTo))
                }
            },
            confirmButton = {
                RedButton(onClick = {
                    viewModel.onConjugationFormSelected(form.selectionKey)
                    viewModel.onConjugationFormDetailsDismissed()
                }) {
                    Text(
                        if (form.formKey == "DICTIONARY") {
                            stringResource(R.string.conjugation_always_selected)
                        } else if (form.selectionKey in uiState.selectedConjugationFormKeys) {
                            stringResource(R.string.conjugation_deselect)
                        } else {
                            stringResource(R.string.conjugation_select)
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun String.localizedDisplayName(): String = when (uppercase()) {
    "VERB" -> stringResource(R.string.conjugation_verb)
    "ADJECTIVE" -> stringResource(R.string.conjugation_adjective)
    else -> this
}

@Composable
private fun NumberSelectionContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.numbers_selection_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.88f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            NumberMagnitude.values().forEach { magnitude ->
                val selected = magnitude == uiState.numberMagnitude
                RedButton(onClick = { viewModel.onNumberMagnitudeSelected(magnitude) }) {
                    CheckMarkedText(numberMagnitudeLabel(magnitude), checked = selected)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.12f),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.End
        ) {
            RedButton(onClick = viewModel::onBackClicked) {
                Text(stringResource(R.string.back_button))
            }
        }
    }
}

@Composable
private fun numberMagnitudeLabel(magnitude: NumberMagnitude): String = when (magnitude) {
    NumberMagnitude.UNITS -> stringResource(R.string.numbers_magnitude_units)
    NumberMagnitude.TENS -> stringResource(R.string.numbers_magnitude_tens)
    NumberMagnitude.HUNDREDS -> stringResource(R.string.numbers_magnitude_hundreds)
    NumberMagnitude.THOUSANDS -> stringResource(R.string.numbers_magnitude_thousands)
    NumberMagnitude.TEN_THOUSANDS -> stringResource(R.string.numbers_magnitude_ten_thousands)
    NumberMagnitude.HUNDRED_THOUSANDS -> stringResource(R.string.numbers_magnitude_hundred_thousands)
    NumberMagnitude.MILLIONS -> stringResource(R.string.numbers_magnitude_millions)
    NumberMagnitude.TEN_MILLIONS -> stringResource(R.string.numbers_magnitude_ten_millions)
    NumberMagnitude.OKU -> stringResource(R.string.numbers_magnitude_oku)
}

@Composable
private fun SettingsContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(16.dp))
    Text(stringResource(R.string.settings_language_title), style = MaterialTheme.typography.titleMedium)
    var languageExpanded by remember { mutableStateOf(false) }
    Box {
        RedButton(onClick = { languageExpanded = true }) {
            Text(
                "${stringResource(R.string.settings_language)}: " +
                    stringResource(uiState.appLanguage.labelResource())
            )
        }
        DropdownMenu(
            expanded = languageExpanded,
            onDismissRequest = { languageExpanded = false }
        ) {
            AppLanguage.values().forEach { language ->
                DropdownMenuItem(
                    text = { Text(stringResource(language.labelResource())) },
                    onClick = {
                        viewModel.onAppLanguageChanged(language)
                        languageExpanded = false
                    }
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(stringResource(R.string.settings_quiz_title), style = MaterialTheme.typography.titleMedium)
    SettingSwitchRow(
        label = stringResource(R.string.settings_show_romaji),
        checked = uiState.showRomaji,
        onCheckedChange = viewModel::onShowRomajiChanged
    )
    SettingSwitchRow(
        label = stringResource(R.string.settings_show_kana),
        checked = uiState.showKanaInVocabulary,
        onCheckedChange = viewModel::onShowKanaChanged
    )
    SettingSwitchRow(
        label = stringResource(R.string.settings_show_kanji_meaning),
        checked = uiState.showKanjiMeaning,
        onCheckedChange = viewModel::onShowKanjiMeaningChanged
    )

    var expanded by remember { mutableStateOf(false) }
    Box {
        RedButton(onClick = { expanded = true }) {
            Text("${stringResource(R.string.settings_quiz_questions)}: ${uiState.quizQuestionCount}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (5..100 step 5).forEach { count ->
                DropdownMenuItem(
                    text = { Text(count.toString()) },
                    onClick = {
                        viewModel.onQuizQuestionCountChanged(count)
                        expanded = false
                    }
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    var multipleChoiceExpanded by remember { mutableStateOf(false) }
    Box {
        RedButton(onClick = { multipleChoiceExpanded = true }) {
            Text(
                "${stringResource(R.string.settings_multiple_choice_answers)}: " +
                    uiState.multipleChoiceAnswerCount
            )
        }
        DropdownMenu(
            expanded = multipleChoiceExpanded,
            onDismissRequest = { multipleChoiceExpanded = false }
        ) {
            listOf(4, 5, 6).forEach { answerCount ->
                DropdownMenuItem(
                    text = { Text(answerCount.toString()) },
                    onClick = {
                        viewModel.onMultipleChoiceAnswerCountChanged(answerCount)
                        multipleChoiceExpanded = false
                    }
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
    uiState.feedback?.let { Text(it) }
    RedButton(onClick = viewModel::onBackClicked) {
        Text(stringResource(R.string.back_button))
    }
}

@androidx.annotation.StringRes
private fun AppLanguage.labelResource(): Int = when (this) {
    AppLanguage.ENGLISH -> R.string.language_english
    AppLanguage.SPANISH -> R.string.language_spanish
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Red,
                checkedTrackColor = Color.Red.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
private fun RedButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Red,
            contentColor = Color.White,
            disabledContainerColor = Color.LightGray,
            disabledContentColor = Color.DarkGray
        ),
        content = content
    )
}

@Composable
private fun CheckMarkedText(
    text: String,
    checked: Boolean,
    style: TextStyle? = null
) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (checked) {
                append(" ")
                withStyle(SpanStyle(color = FEEDBACK_GREEN)) {
                    append("✓")
                }
            }
        },
        style = style ?: LocalTextStyle.current
    )
}

@Composable
private fun QuizFeedback(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState) {
    val feedback = uiState.quizFeedback ?: return
    val bodyStyle = LocalTextStyle.current
    Text(
        text = feedback,
        style = bodyStyle.copy(
            fontSize = (bodyStyle.fontSize.value + 4f).sp,
            color = when (uiState.quizFeedbackWasCorrect) {
                true -> FEEDBACK_GREEN
                false -> Color.Red
                null -> bodyStyle.color
            }
        )
    )
}

@Composable
private fun VocabularyListContent(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState, viewModel: HomeViewModel) {
    Text(text = stringResource(R.string.entries_title), style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(uiState.vocabularies) { entry ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = entry.japanese, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${entry.reading} · " +
                        entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = viewModel::onBackClicked) {
        Text(stringResource(R.string.back_button))
    }
}

@Composable
private fun QuizModeContent(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState, viewModel: HomeViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = stringResource(R.string.quiz_mode_title),
            color = Color.Black,
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (uiState.studyArea == StudyArea.CONJUGATION) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column {
                    QuizDeckSelector(uiState, viewModel)
                    Spacer(modifier = Modifier.height(12.dp))
                    QuizModeButton(
                        viewModel,
                        QuizMode.CONJUGATION_STUDY,
                        stringResource(R.string.quiz_study_conjugation_button)
                    )
                    QuizModeButton(
                        viewModel,
                        QuizMode.CONJUGATION_SELECTION,
                        stringResource(R.string.quiz_conjugation_selection_button)
                    )
                    QuizModeButton(
                        viewModel,
                        QuizMode.CONJUGATION_WRITTEN,
                        stringResource(R.string.quiz_conjugation_written_button)
                    )
                }
            }
        } else if (uiState.studyArea != StudyArea.NUMBERS) {
            QuizDeckSelector(uiState, viewModel)
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (uiState.studyArea == StudyArea.CONJUGATION) {
            uiState.conjugationDeckWarning?.let { warning ->
                Text(
                    text = warning,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.studyArea == StudyArea.CONJUGATION) {
            Spacer(modifier = Modifier.height(4.dp))
        } else if (uiState.studyArea == StudyArea.NUMBERS) {
            Text(
                text = stringResource(R.string.numbers_quiz_title),
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(
                    R.string.numbers_selected_magnitude,
                    numberMagnitudeLabel(uiState.numberMagnitude)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            QuizModeButton(
                viewModel,
                QuizMode.NUMBERS_STUDY,
                stringResource(R.string.quiz_study_button)
            )
            QuizModeButton(
                viewModel,
                QuizMode.NUMBERS_KANJI_TO_ARABIC_WRITTEN,
                stringResource(R.string.numbers_kanji_to_arabic_button)
            )
            QuizModeButton(
                viewModel,
                QuizMode.NUMBERS_ARABIC_TO_KANJI_SELECTION,
                stringResource(R.string.numbers_arabic_to_kanji_button)
            )
            QuizModeButton(
                viewModel,
                QuizMode.NUMBERS_READING_SELECTION,
                stringResource(R.string.numbers_reading_selection_button)
            )
            QuizModeButton(
                viewModel,
                QuizMode.NUMBERS_READING_WRITTEN,
                stringResource(R.string.numbers_reading_written_button)
            )
        } else if (uiState.studyArea == StudyArea.VOCABULARY) {
            Text(
                text = stringResource(R.string.quiz_vocabulary_title),
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.STUDY, stringResource(R.string.quiz_study_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.JAPANESE_TO_SPANISH_SELECTION, stringResource(R.string.quiz_jp_to_es_selection_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.JAPANESE_TO_SPANISH_WRITTEN, stringResource(R.string.quiz_jp_to_es_written_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.SPANISH_TO_JAPANESE_SELECTION, stringResource(R.string.quiz_es_to_jp_selection_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.SPANISH_TO_JAPANESE_WRITTEN, stringResource(R.string.quiz_es_to_jp_written_button))
        } else {
            Text(
                text = stringResource(R.string.quiz_kanji_title),
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.KANJI_STUDY, stringResource(R.string.quiz_study_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.KANJI_TO_SPANISH_SELECTION, stringResource(R.string.quiz_kanji_to_es_selection_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.SPANISH_TO_KANJI_SELECTION, stringResource(R.string.quiz_es_to_kanji_selection_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.KANJI_TO_READINGS_SELECTION, stringResource(R.string.quiz_kanji_to_readings_selection_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.READINGS_TO_KANJI_SELECTION, stringResource(R.string.quiz_readings_to_kanji_selection_button))
            QuizModeButton(viewModel, com.jpmigaku.app.presentation.viewmodel.QuizMode.FIND_KANJI_SELECTION, stringResource(R.string.quiz_find_kanji_selection_button))
        }
        Spacer(modifier = Modifier.height(16.dp))
        uiState.feedback?.let { Text(it, color = Color.Black) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            RedButton(onClick = viewModel::onBackClicked) {
                Text(stringResource(R.string.back_button))
            }
        }
    }

}

@Composable
private fun QuizDeckSelector(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    val allowedKind = when (uiState.studyArea) {
        StudyArea.KANJI -> "KANJI"
        StudyArea.VOCABULARY, StudyArea.CONJUGATION -> "VOCABULARY"
        StudyArea.NUMBERS -> return
    }
    val decks = uiState.decks.filter { deck ->
        deck.kind == allowedKind &&
            (uiState.studyArea != StudyArea.CONJUGATION ||
                deck.id in uiState.conjugationDeckIds)
    }
    val selectedDeck = decks.firstOrNull { it.id == uiState.selectedQuizDeckId }
    var expanded by remember { mutableStateOf(false) }

    Text(
        text = stringResource(R.string.quiz_deck_selector_title),
        color = Color.Black,
        style = MaterialTheme.typography.labelLarge
    )
    Box {
        RedButton(onClick = { expanded = true }, enabled = decks.isNotEmpty()) {
            Text(
                selectedDeck?.let { displayedDeckName(it.name, it.kind) }
                    ?: stringResource(R.string.quiz_deck_select_hint)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            decks.forEach { deck ->
                DropdownMenuItem(
                    text = { Text(displayedDeckName(deck.name, deck.kind)) },
                    onClick = {
                        viewModel.onQuizDeckSelected(deck.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun QuizModeButton(
    viewModel: HomeViewModel,
    mode: com.jpmigaku.app.presentation.viewmodel.QuizMode,
    label: String
) {
    RedButton(onClick = { viewModel.onStartQuizClicked(mode) }) {
        Text(label)
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun SearchContent(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState, viewModel: HomeViewModel) {
    Text(text = stringResource(R.string.search_title), style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = uiState.searchQuery,
        onValueChange = viewModel::onSearchQueryChanged,
        label = { Text(stringResource(R.string.search_hint)) },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Button(onClick = viewModel::onPerformSearch) {
        Text(stringResource(R.string.search_button))
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (uiState.searchResults.isNotEmpty()) {
        Text(
            text = stringResource(R.string.quiz_search_results, uiState.searchResults.size),
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.searchResults) { entry ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = entry.japanese, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${entry.reading} · " +
                            entry.meaningFor(uiState.appLanguage.languageTag).orEmpty()
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = viewModel::onBackClicked) {
        Text(stringResource(R.string.back_button))
    }
}

@Composable
private fun StatisticsContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = stringResource(R.string.statistics_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        StatisticsTopic.values().forEach { topic ->
            val summary = uiState.topicStatistics[topic] ?: TopicStatisticsSummary()
            RedButton(
                onClick = { viewModel.onStatisticsTopicClicked(topic) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(topic.titleResource()))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                stringResource(
                    R.string.statistics_basic_summary,
                    summary.savedCount,
                    summary.attempts,
                    summary.correctCount,
                    summary.incorrectCount
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        uiState.feedback?.let { Text(it, color = Color.Red) }
        RedButton(onClick = viewModel::onBackClicked) {
            Text(stringResource(R.string.back_button))
        }
    }
}

@Composable
private fun StatisticsDetailContent(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState,
    viewModel: HomeViewModel
) {
    val topic = uiState.selectedStatisticsTopic ?: return
    val summary = uiState.topicStatistics[topic] ?: TopicStatisticsSummary()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                stringResource(topic.titleResource()),
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.statistics_attempts, summary.attempts))
            Text(stringResource(R.string.statistics_correct, summary.correctCount))
            Text(stringResource(R.string.statistics_incorrect, summary.incorrectCount))
        }
        if (topic != StatisticsTopic.NUMBERS) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(stringResource(topic.knownCountResource(), summary.knownCount))
                Text(stringResource(topic.masteredCountResource(), summary.masteredCount))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.statistics_common_errors_title),
                    style = MaterialTheme.typography.titleMedium
                )
                if (summary.commonErrors.isEmpty()) {
                    Text(stringResource(R.string.statistics_no_common_errors))
                }
            }
            items(summary.commonErrors, key = { it.id }) { error ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(error.label, style = MaterialTheme.typography.titleSmall)
                    if (error.detail.isNotBlank()) Text(error.detail)
                    Text(
                        stringResource(
                            R.string.statistics_common_error_metrics,
                            (error.accuracyRate * 100).toInt(),
                            error.incorrectCount
                        )
                    )
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(8.dp))
            RedButton(onClick = viewModel::onBackClicked) {
                Text(stringResource(R.string.back_button))
            }
        }
    }
}

private fun StatisticsTopic.titleResource(): Int = when (this) {
    StatisticsTopic.VOCABULARY -> R.string.statistics_vocabulary_title
    StatisticsTopic.KANJI -> R.string.statistics_kanji_title
    StatisticsTopic.CONJUGATION -> R.string.statistics_conjugation_title
    StatisticsTopic.NUMBERS -> R.string.statistics_numbers_title
}

private fun StatisticsTopic.knownCountResource(): Int = when (this) {
    StatisticsTopic.VOCABULARY -> R.string.statistics_vocabulary_known
    StatisticsTopic.KANJI -> R.string.statistics_kanji_known
    StatisticsTopic.CONJUGATION -> R.string.statistics_conjugation_known
    StatisticsTopic.NUMBERS -> error("Numbers do not show known-item counts")
}

private fun StatisticsTopic.masteredCountResource(): Int = when (this) {
    StatisticsTopic.VOCABULARY -> R.string.statistics_vocabulary_mastered
    StatisticsTopic.KANJI -> R.string.statistics_kanji_mastered
    StatisticsTopic.CONJUGATION -> R.string.statistics_conjugation_mastered
    StatisticsTopic.NUMBERS -> error("Numbers do not show mastered-item counts")
}

@Composable
private fun QuizContent(uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState, viewModel: HomeViewModel) {
    if (uiState.quizCompleted) {
        Text(
            text = stringResource(
                if (uiState.quizMode == QuizMode.NUMBERS_STUDY) {
                    R.string.numbers_study_completed_title
                } else {
                    R.string.quiz_completed_title
                }
            ),
            color = Color.Black,
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (uiState.quizMode != QuizMode.NUMBERS_STUDY) {
            Text(stringResource(R.string.quiz_correct_answers, uiState.quizCorrectAnswers))
            Text(stringResource(R.string.quiz_incorrect_answers, uiState.quizIncorrectAnswers))
        }
        Spacer(modifier = Modifier.height(16.dp))
        RedButton(onClick = viewModel::onBackClicked) {
            Text(stringResource(R.string.back_button))
        }
        return
    }
    uiState.quizNumber?.let { number ->
        NumberQuizContent(uiState, number, viewModel)
        return
    }
    if (uiState.quizEntry == null) {
        Text(
            text = stringResource(R.string.quiz_empty_message),
            color = Color.Black,
            style = MaterialTheme.typography.bodyLarge
        )
        return
    }

    Text(
        text = stringResource(R.string.quiz_title),
        color = Color.Black,
        style = MaterialTheme.typography.headlineSmall
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        stringResource(R.string.quiz_questions_remaining, uiState.quizQuestionsRemaining),
        color = Color.Black,
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = buildQuizCardText(uiState),
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp)
    )
    Spacer(modifier = Modifier.height(12.dp))

    when {
        uiState.quizMode.usesSelectionOptions() -> {
            uiState.quizOptions.forEach { option ->
                RedButton(onClick = { viewModel.onQuizOptionSelected(option) }) {
                    Text(
                        formatQuizOption(
                            option = option,
                            quizMode = uiState.quizMode,
                            entries = uiState.vocabularies,
                            showKana = uiState.showKanaInVocabulary,
                            showRomaji = uiState.showRomaji,
                            furiganaLabel = stringResource(R.string.furigana_label),
                            romajiLabel = stringResource(R.string.romaji_label)
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        uiState.quizMode.isStudyMode() -> {
            RedButton(onClick = viewModel::onSubmitQuizAnswer) {
                Text(stringResource(R.string.quiz_next_button))
            }
        }

        else -> {
            OutlinedTextField(
                value = uiState.quizAnswer,
                onValueChange = viewModel::onQuizAnswerChanged,
                label = { Text(stringResource(R.string.quiz_answer_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))
            RedButton(onClick = viewModel::onSubmitQuizAnswer) {
                Text(stringResource(R.string.submit_button))
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    QuizFeedback(uiState)
}

@Composable
private fun buildQuizCardText(
    uiState: com.jpmigaku.app.presentation.viewmodel.HomeUiState
): AnnotatedString {
    val entry = requireNotNull(uiState.quizEntry)
    val languageTag = uiState.appLanguage.languageTag
    val meaningLanguage = stringResource(uiState.appLanguage.labelResource())
    val prompts = QuizPromptStrings(
        translateToMeaning = stringResource(R.string.quiz_prompt_translate_to_meaning, meaningLanguage),
        meaningToJapanese = stringResource(R.string.quiz_prompt_meaning_to_japanese),
        study = stringResource(R.string.quiz_prompt_study),
        studyKanji = stringResource(R.string.quiz_prompt_study_kanji),
        selectMeaning = stringResource(R.string.quiz_prompt_select_meaning),
        selectKanji = stringResource(R.string.quiz_prompt_select_kanji),
        selectReading = stringResource(R.string.quiz_prompt_select_reading),
        findKanji = stringResource(R.string.quiz_prompt_find_kanji),
        studyConjugation = stringResource(R.string.quiz_prompt_study_conjugation),
        conjugate = stringResource(R.string.quiz_prompt_conjugate),
        noReading = stringResource(R.string.quiz_no_reading),
        formLabel = stringResource(R.string.quiz_form_label),
        jmdictLabel = stringResource(R.string.quiz_jmdict_label)
    )
    return buildAnnotatedString {
        when (uiState.quizMode) {
            QuizMode.JAPANESE_TO_SPANISH -> {
                append(prompts.translateToMeaning)
                appendQuizEntry(entry)
                if (uiState.showKanjiMeaning && entry.kind == "KANJI") {
                    appendQuizMeaning(entry, languageTag)
                }
            }

            QuizMode.JAPANESE_TO_SPANISH_SELECTION,
            QuizMode.JAPANESE_TO_SPANISH_WRITTEN -> {
                append(prompts.translateToMeaning)
                appendQuizEntry(entry)
            }

            QuizMode.SPANISH_TO_JAPANESE,
            QuizMode.SPANISH_TO_JAPANESE_SELECTION,
            QuizMode.SPANISH_TO_JAPANESE_WRITTEN -> {
                append(prompts.meaningToJapanese)
                append("\n")
                append(entry.meaningFor(languageTag).orEmpty())
            }

            QuizMode.STUDY -> {
                append(prompts.study)
                appendQuizEntry(entry, includeMeaning = true, languageTag = languageTag)
            }

            QuizMode.KANJI_STUDY -> {
                append(prompts.studyKanji)
                appendQuizEntry(entry)
                if (uiState.showKanjiMeaning) appendQuizMeaning(entry, languageTag)
            }

            QuizMode.KANJI_TO_SPANISH_SELECTION -> {
                append(prompts.selectMeaning)
                appendQuizEntry(entry)
                if (uiState.showKanjiMeaning) appendQuizMeaning(entry, languageTag)
            }

            QuizMode.SPANISH_TO_KANJI_SELECTION -> {
                append(prompts.selectKanji)
                append("\n")
                append(entry.meaningFor(languageTag).orEmpty())
            }

            QuizMode.KANJI_TO_READINGS_SELECTION -> {
                append(prompts.selectReading)
                appendQuizKanji(entry)
                if (uiState.showKanjiMeaning) appendQuizMeaning(entry, languageTag)
            }

            QuizMode.READINGS_TO_KANJI_SELECTION -> {
                append(prompts.selectKanji)
                appendQuizReadings(entry, prompts.noReading)
                if (uiState.showKanjiMeaning) appendQuizMeaning(entry, languageTag)
            }

            QuizMode.FIND_KANJI_SELECTION -> {
                append(prompts.findKanji)
                uiState.quizKanjiQuestion?.let(::appendKanjiQuizQuestion)
            }

            QuizMode.CONJUGATION_STUDY -> {
                append(prompts.studyConjugation)
                uiState.quizConjugationQuestion?.let {
                    appendConjugationQuizQuestion(it, languageTag, prompts)
                }
            }

            QuizMode.CONJUGATION_SELECTION,
            QuizMode.CONJUGATION_WRITTEN -> {
                append(prompts.conjugate)
                uiState.quizConjugationQuestion?.let {
                    appendConjugationQuizPrompt(it, languageTag, prompts)
                }
            }

            QuizMode.NUMBERS_STUDY,
            QuizMode.NUMBERS_KANJI_TO_ARABIC_WRITTEN,
            QuizMode.NUMBERS_ARABIC_TO_KANJI_SELECTION,
            QuizMode.NUMBERS_READING_SELECTION,
            QuizMode.NUMBERS_READING_WRITTEN -> Unit
        }
    }
}

private fun AnnotatedString.Builder.appendConjugationQuizQuestion(
    question: com.jpmigaku.app.domain.model.ConjugationQuizQuestion,
    languageTag: String,
    prompts: QuizPromptStrings
) {
    withStyle(SpanStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold)) {
        append("\n")
        append(question.vocabularyEntry.japanese)
    }

    withStyle(SpanStyle(fontSize = 22.sp)) {
        append("\n")
        append(question.vocabularyEntry.reading)
        append("\n")
        append(question.vocabularyEntry.meaningFor(languageTag).orEmpty())
        append("\n")
        append("${prompts.formLabel}: ")
        append("${question.formDisplayName}: ${question.conjugatedText}")
        append("\n")
        append("${prompts.jmdictLabel}: ${question.classificationTag}")
    }
}

private fun AnnotatedString.Builder.appendConjugationQuizPrompt(
    question: com.jpmigaku.app.domain.model.ConjugationQuizQuestion,
    languageTag: String,
    prompts: QuizPromptStrings
) {
    withStyle(SpanStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold)) {
        append("\n")
        append(question.vocabularyEntry.japanese)
    }
    withStyle(SpanStyle(fontSize = 22.sp)) {
        append("\n")
        append(question.vocabularyEntry.reading)
        append("\n")
        append(question.vocabularyEntry.meaningFor(languageTag).orEmpty())
        append("\n")
        append("${prompts.formLabel}: ${question.formDisplayName}")
        append("\n")
        append("${prompts.jmdictLabel}: ${question.classificationTag}")
    }
}

private fun AnnotatedString.Builder.appendKanjiQuizQuestion(question: KanjiQuizQuestion) {
    withStyle(
        SpanStyle(
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    ) {
        append("\n")
        append(question.maskedWord)
    }
    withStyle(SpanStyle(fontSize = 24.sp)) {
        append("\n")
        append(question.reading)
    }
}

private fun AnnotatedString.Builder.appendQuizEntry(
    entry: VocabularyEntry,
    includeMeaning: Boolean = false,
    languageTag: String = "es"
) {
    appendQuizKanji(entry)
    if (entry.reading.isNotBlank()) {
        withStyle(SpanStyle(fontSize = 24.sp)) {
            append("\n")
            append(entry.reading)
        }
    }
    if (includeMeaning) appendQuizMeaning(entry, languageTag)
}

private fun AnnotatedString.Builder.appendQuizKanji(entry: VocabularyEntry) {
    withStyle(
        SpanStyle(
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    ) {
        append("\n")
        append(entry.japanese)
    }
}

private fun AnnotatedString.Builder.appendQuizReadings(
    entry: VocabularyEntry,
    noReadingLabel: String
) {
    withStyle(SpanStyle(fontSize = 24.sp)) {
        append("\n")
        append(entry.reading.ifBlank { noReadingLabel })
    }
}

private fun AnnotatedString.Builder.appendQuizMeaning(
    entry: VocabularyEntry,
    languageTag: String
) {
    withStyle(SpanStyle(fontSize = 24.sp)) {
        append("\n")
        append(entry.meaningFor(languageTag).orEmpty())
    }
}

private data class QuizPromptStrings(
    val translateToMeaning: String,
    val meaningToJapanese: String,
    val study: String,
    val studyKanji: String,
    val selectMeaning: String,
    val selectKanji: String,
    val selectReading: String,
    val findKanji: String,
    val studyConjugation: String,
    val conjugate: String,
    val noReading: String,
    val formLabel: String,
    val jmdictLabel: String
)

private fun QuizMode.usesSelectionOptions(): Boolean = when (this) {
    QuizMode.JAPANESE_TO_SPANISH_SELECTION,
    QuizMode.SPANISH_TO_JAPANESE_SELECTION,
    QuizMode.KANJI_TO_SPANISH_SELECTION,
    QuizMode.SPANISH_TO_KANJI_SELECTION,
    QuizMode.KANJI_TO_READINGS_SELECTION,
    QuizMode.READINGS_TO_KANJI_SELECTION,
    QuizMode.FIND_KANJI_SELECTION -> true

    else -> false
}

private fun QuizMode.isStudyMode(): Boolean =
    this == QuizMode.STUDY || this == QuizMode.KANJI_STUDY || this == QuizMode.CONJUGATION_STUDY
