package com.sikap.reviewer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.SampleItem
import com.sikap.reviewer.domain.Drill
import com.sikap.reviewer.domain.ClassroomCase

@Composable
fun SamplePracticeContent(viewModel: SamplePracticeViewModel, openFlashcards: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.item
    BackHandler(enabled = state.runId != null, onBack = viewModel::close)
    Text(
        stringResource(state.round?.title() ?: R.string.sample_practice),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
    when {
        state.runId == null -> {
            Text(stringResource(R.string.sample_practice_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { viewModel.start() }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.start_practice))
            }
            TextButton(onClick = openFlashcards, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.flashcards))
            }
        }
        item == null -> {
            val correct = state.correct
            Text(stringResource(R.string.practice_result, correct, state.submitted.size))
            if (state.round != null) RoundReview(state)
            Button(onClick = viewModel::repeatSet, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.study_again))
            }
            Button(onClick = viewModel::close, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.done))
            }
        }
        else -> {
            val copy = LocalResources.current.questionCopy(item)
            val answer = if (state.showRationale) state.submitted.lastOrNull() else state.selected
            Text(stringResource(R.string.question_position, state.position + 1, state.items.size))
            if (item is ClassroomCase) Text(stringResource(item.kind.label()), color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.practice_disclaimer), style = MaterialTheme.typography.bodySmall)
            Text(copy.prompt, style = MaterialTheme.typography.titleLarge)
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
                Column(Modifier.fillMaxWidth().selectableGroup().padding(8.dp)) {
                    copy.options.forEachIndexed { index, option ->
                        val selected = index == answer
                        val enabled = !state.showRationale && !state.saving && !state.saveFailed
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .selectable(selected, enabled = enabled, role = Role.RadioButton) {
                                    viewModel.select(index)
                                }.padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = selected, onClick = null, enabled = enabled)
                            Text(option)
                        }
                    }
                }
            }
            if (state.showRationale) {
                val correct = answer != null && item.isCorrect(answer)
                Text(
                    stringResource(if (correct) R.string.answer_correct else R.string.answer_incorrect),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (!correct) Text(stringResource(R.string.drill_correct, copy.options[item.correctOption]))
                Text(copy.explanation)
                if (item is Drill) DrillReference(item)
                if (item is ClassroomCase) CaseReference(item)
                Button(onClick = viewModel::next, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(if (state.submitted.size == state.items.size) R.string.view_result else R.string.next_question))
                }
            } else {
                if (state.saveFailed) {
                    Text(stringResource(R.string.practice_save_failed), color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = viewModel::submit,
                    enabled = answer != null && !state.saving,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    val label = when {
                        state.saving -> R.string.profile_saving
                        state.saveFailed -> R.string.retry
                        else -> R.string.check_answer
                    }
                    Text(stringResource(label))
                }
            }
            TextButton(onClick = viewModel::close, enabled = !state.saving) {
                Text(stringResource(R.string.exit_practice))
            }
        }
    }
}

@Composable
fun PracticeProgressContent(viewModel: SamplePracticeViewModel) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val summary = progress.summary
    when {
        progress.failed -> {
            Text(stringResource(R.string.practice_read_failed), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = viewModel::loadProgress) { Text(stringResource(R.string.retry)) }
        }
        summary == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
        summary.answered == 0 -> Text(stringResource(R.string.progress_empty))
        else -> {
            Text(
                stringResource(R.string.sample_practice_history),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(R.string.practice_result, summary.correct, summary.answered))
            Text(stringResource(R.string.practice_history_note), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

internal fun sampleCopy(item: SampleItem): Triple<Int, Int, Int> = when (item) {
    SampleItem.Evidence -> Triple(R.string.question_evidence, R.array.options_evidence, R.string.rationale_evidence)
    SampleItem.Departure -> Triple(R.string.question_departure, R.array.options_departure, R.string.rationale_departure)
    SampleItem.Witness -> Triple(R.string.question_witness, R.array.options_witness, R.string.rationale_witness)
    SampleItem.Rainfall -> Triple(R.string.question_rainfall, R.array.options_rainfall, R.string.rationale_rainfall)
    SampleItem.Forecast -> Triple(R.string.question_forecast, R.array.options_forecast, R.string.rationale_forecast)
    SampleItem.Ratio -> Triple(R.string.question_ratio, R.array.options_ratio, R.string.rationale_ratio)
    SampleItem.Alignment -> Triple(R.string.question_alignment, R.array.options_alignment, R.string.rationale_alignment)
    SampleItem.Feedback -> Triple(R.string.question_feedback, R.array.options_feedback, R.string.rationale_feedback)
    SampleItem.Fraction -> Triple(R.string.question_fraction, R.array.options_fraction, R.string.rationale_fraction)
    SampleItem.Reading -> Triple(R.string.question_reading, R.array.options_reading, R.string.rationale_reading)
    SampleItem.Formative -> Triple(R.string.question_formative, R.array.options_formative, R.string.rationale_formative)
    SampleItem.LearningOutcome -> Triple(R.string.question_outcome, R.array.options_outcome, R.string.rationale_outcome)
}
