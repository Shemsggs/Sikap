package com.sikap.reviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.CaseKind
import com.sikap.reviewer.domain.CaseSource
import com.sikap.reviewer.domain.ClassroomCase
import com.sikap.reviewer.domain.ClassroomRound
import com.sikap.reviewer.domain.ReviewAnswer

internal fun ClassroomRound.title() = when (this) {
    ClassroomRound.Assessment -> R.string.cases_assessment
    ClassroomRound.Inclusion -> R.string.cases_inclusion
}

internal fun CaseKind.label() = when (this) {
    CaseKind.Concept -> R.string.cases_concept
    CaseKind.Principle -> R.string.cases_principle
    CaseKind.Action -> R.string.cases_action
}

internal fun ClassroomCase.content() = when (this) {
    ClassroomCase.Use -> R.array.case_use
    ClassroomCase.Scale -> R.array.case_scale
    ClassroomCase.Decimals -> R.array.case_decimals
    ClassroomCase.Criteria -> R.array.case_criteria
    ClassroomCase.Writing -> R.array.case_writing
    ClassroomCase.Journal -> R.array.case_journal
    ClassroomCase.Units -> R.array.case_units
    ClassroomCase.Rubric -> R.array.case_rubric
    ClassroomCase.Portfolio -> R.array.case_portfolio
    ClassroomCase.Transfer -> R.array.case_transfer
    ClassroomCase.Alignment -> R.array.case_alignment
    ClassroomCase.Voices -> R.array.case_voices
    ClassroomCase.Map -> R.array.case_map
    ClassroomCase.Support -> R.array.case_support
    ClassroomCase.Group -> R.array.case_group
    ClassroomCase.Context -> R.array.case_context
    ClassroomCase.Language -> R.array.case_language
    ClassroomCase.Readiness -> R.array.case_readiness
    ClassroomCase.Sequence -> R.array.case_sequence
    ClassroomCase.Access -> R.array.case_access
}

@Composable
internal fun CaseReference(item: ClassroomCase) {
    when (item.source) {
        CaseSource.Assessment -> SourceLink(R.string.cases_source, "https://www.deped.gov.ph/wp-content/uploads/2015/04/DO_s2015_08.pdf")
        CaseSource.Standards -> SourceLink(R.string.cases_standards, "https://www.deped.gov.ph/wp-content/uploads/2017/08/DO_s2017_042-1.pdf")
    }
}

@Composable
internal fun ClassroomRounds(practice: SamplePracticeViewModel) {
    LaunchedEffect(practice) { practice.loadRounds() }
    val state by practice.classroom.collectAsStateWithLifecycle()
    val rounds = state.rounds
    Text(stringResource(R.string.cases_intro))
    Text(stringResource(R.string.practice_disclaimer), color = MaterialTheme.colorScheme.onSurfaceVariant)
    when {
        state.failed -> {
            Text(stringResource(R.string.practice_read_failed), color = MaterialTheme.colorScheme.error)
            Button(onClick = practice::loadRounds) { Text(stringResource(R.string.retry)) }
        }
        rounds == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
        else -> rounds.forEach { progress ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(progress.round.title()),
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    val count = progress.answers.size
                    if (progress.complete) {
                        Text(stringResource(R.string.cases_score, progress.correct, count))
                    } else if (count > 0) {
                        LinearProgressIndicator(
                            progress = { count.toFloat() / progress.round.questions.size },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Button(
                        onClick = { practice.openRound(progress) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(when {
                            progress.complete -> stringResource(R.string.cases_review)
                            count == 0 -> stringResource(R.string.cases_begin)
                            else -> stringResource(R.string.cases_continue, count + 1)
                        })
                    }
                }
            }
        }
    }
}

@Composable
internal fun RoundReview(state: SamplePracticeState) {
    var expanded by rememberSaveable(state.runId) { mutableStateOf(false) }
    OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(stringResource(if (expanded) R.string.cases_hide else R.string.cases_review))
    }
    if (expanded) {
        state.items.forEachIndexed { index, question ->
            Text(stringResource(R.string.question_position, index + 1, state.items.size))
            AnswerCard(ReviewAnswer(question, state.submitted[index]))
        }
    }
}
