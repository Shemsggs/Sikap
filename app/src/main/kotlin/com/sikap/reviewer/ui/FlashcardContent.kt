package com.sikap.reviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.FlashcardRating
import com.sikap.reviewer.domain.SampleItem
import java.time.LocalDate

@Composable
fun FlashcardContent(viewModel: FlashcardViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val schedule = state.schedule
    val today = LocalDate.now()
    LaunchedEffect(viewModel) { viewModel.load() }

    if (state.readFailed) {
        Text(stringResource(R.string.flashcards_read_failed), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = viewModel::load) { Text(stringResource(R.string.retry)) }
        return
    }
    if (schedule == null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    val available = SampleItem.entries.filter { schedule[it]?.due?.isAfter(today) != true }
    val item = available.firstOrNull()
    if (item == null) {
        Text(stringResource(R.string.flashcards_empty))
        return
    }
    var revealed by rememberSaveable(item.key) { mutableStateOf(false) }
    val copy = sampleCopy(item)
    Text(stringResource(R.string.practice_disclaimer), style = MaterialTheme.typography.bodySmall)
    Text(stringResource(R.string.cards_due, available.size), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(stringResource(copy.first), style = MaterialTheme.typography.titleLarge)
    if (revealed) {
        Text(stringArrayResource(copy.second)[item.correctOption], style = MaterialTheme.typography.titleMedium)
        Text(stringResource(copy.third))
        Text(stringResource(R.string.flashcards_rate))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlashcardRating.entries.forEach { rating ->
                val label = when (rating) {
                    FlashcardRating.Again -> R.string.card_again
                    FlashcardRating.Hard -> R.string.card_hard
                    FlashcardRating.Good -> R.string.card_good
                    FlashcardRating.Easy -> R.string.card_easy
                }
                OutlinedButton(
                    onClick = { viewModel.rate(item, rating, today) },
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) { Text(stringResource(label)) }
            }
        }
        if (state.saveFailed) {
            Text(stringResource(R.string.flashcards_save_failed), color = MaterialTheme.colorScheme.error)
        }
    } else {
        Button(onClick = { revealed = true }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.show_card_answer))
        }
    }
}
