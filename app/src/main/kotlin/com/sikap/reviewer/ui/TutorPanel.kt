package com.sikap.reviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.TutorLanguage
import com.sikap.reviewer.domain.TutorRequest

@Composable
internal fun TutorPanel(account: AccountState, model: AccountViewModel, profile: () -> Unit) {
    val state = account.tutor
    val (title, explanation, check, answer) = stringArrayResource(state.topic ?: R.array.tos_d1_4)
    var expanded by remember(state.topic) { mutableStateOf(false) }
    val suggestion = stringResource(R.string.tutor_example, title)
    val announce = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    Text(stringResource(R.string.tutor_title), Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineSmall)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.tutor_lesson, title), style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { expanded = !expanded }) {
                Text(stringResource(if (expanded) R.string.tutor_close else R.string.tutor_sample))
            }
            if (expanded) {
                Text(stringResource(R.string.tutor_local), style = MaterialTheme.typography.labelMedium)
                Text(explanation)
                Text(check, style = MaterialTheme.typography.titleSmall)
                Text(answer)
            }
            if (state.draft.isBlank()) {
                Text(suggestion)
                TextButton(onClick = { model.setTutorDraft(suggestion) }) {
                    Text(stringResource(R.string.tutor_use))
                }
            }
        }
    }
    Text(stringResource(R.string.tutor_language), style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TutorLanguage.entries.forEach { language ->
            val label = when (language) {
                TutorLanguage.English -> R.string.tutor_en
                TutorLanguage.Filipino -> R.string.tutor_fil
                TutorLanguage.Taglish -> R.string.tutor_taglish
            }
            FilterChip(
                selected = state.language == language,
                onClick = { model.setTutorLanguage(language) },
                enabled = !state.sending,
                label = { Text(stringResource(label)) },
            )
        }
    }
    OutlinedTextField(
        value = state.draft,
        onValueChange = model::setTutorDraft,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.sending,
        label = { Text(stringResource(R.string.tutor_question)) },
        supportingText = { Text(stringResource(R.string.tutor_count, state.draft.length, TutorRequest.MAX_PROMPT)) },
        minLines = 3, maxLines = 7,
    )
    Text(stringResource(R.string.tutor_privacy), style = MaterialTheme.typography.bodySmall)
    when {
        !account.configured -> Text(stringResource(R.string.ai_unavailable))
        account.busy -> {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.sending) Text(stringResource(R.string.tutor_waiting), announce)
        }
        account.account == null -> {
            if (account.error == R.string.account_session_expired) Text(stringResource(R.string.account_session_expired))
            TextButton(onClick = profile) { Text(stringResource(R.string.tutor_profile)) }
        }
        else -> Button(onClick = model::askTutor, enabled = state.draft.isNotBlank()) {
            Text(stringResource(R.string.tutor_send))
        }
    }
    state.error?.let { Text(stringResource(it), announce, color = MaterialTheme.colorScheme.error) }
    if (state.draft.isNotEmpty() || state.turns.isNotEmpty()) {
        TextButton(onClick = model::clearTutor, enabled = !state.sending) {
            Text(stringResource(R.string.tutor_clear))
        }
    }
    if (state.turns.isNotEmpty()) Text(stringResource(R.string.tutor_recent), style = MaterialTheme.typography.labelLarge)
    state.turns.forEach { turn ->
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(turn.question, style = MaterialTheme.typography.titleMedium)
                SelectionContainer { Text(turn.answer, announce) }
            }
        }
    }
}
