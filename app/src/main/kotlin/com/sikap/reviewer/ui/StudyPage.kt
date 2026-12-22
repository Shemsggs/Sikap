package com.sikap.reviewer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.Drill
import com.sikap.reviewer.domain.ClassroomCase
import com.sikap.reviewer.domain.ReviewAnswer
import com.sikap.reviewer.domain.StudySubject

private enum class Section { Home, Subjects, Review, Classroom }

@Composable
internal fun StudyPage(
    practice: SamplePracticeViewModel, openFlashcards: () -> Unit, openGuide: () -> Unit,
    openTutor: (Int) -> Unit,
) {
    val session by practice.state.collectAsStateWithLifecycle()
    var section by rememberSaveable { mutableStateOf(Section.Home) }
    var subject by rememberSaveable { mutableStateOf<StudySubject?>(null) }
    val selected = subject
    val back = {
        when {
            section == Section.Review && subject != null -> section = Section.Subjects
            subject != null -> subject = null
            else -> section = Section.Home
        }
    }
    BackHandler(enabled = session.runId == null && section != Section.Home, onBack = back)
    when {
        session.runId != null -> Page(R.string.nav_study, session.runId to session.position) {
            SamplePracticeContent(practice, openFlashcards)
        }
        section == Section.Review -> AnswerReview(practice, selected, back)
        section == Section.Classroom -> Page(R.string.cases_title) {
            StudyBack(R.string.back_to_study, back)
            ClassroomRounds(practice)
        }
        selected != null -> Page(selected.title()) {
            StudyBack(R.string.study_by_subject, back)
            OutlinedButton(onClick = { section = Section.Review }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.study_review))
            }
            SubjectLessons(selected, practice, openTutor)
        }
        section == Section.Subjects -> Page(R.string.study_by_subject) {
            StudyBack(R.string.back_to_study, back)
            SubjectList { subject = it }
        }
        else -> Page(R.string.nav_study) {
            val wide = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            Button(onClick = { section = Section.Subjects }, modifier = wide) {
                Text(stringResource(R.string.study_by_subject))
            }
            OutlinedButton(onClick = { section = Section.Classroom }, modifier = wide) {
                Text(stringResource(R.string.cases_title))
            }
            OutlinedButton(onClick = { section = Section.Review }, modifier = wide) {
                Text(stringResource(R.string.study_review))
            }
            OutlinedButton(onClick = openGuide, modifier = wide) {
                Text(stringResource(R.string.guide_title))
            }
            SamplePracticeContent(practice, openFlashcards)
        }
    }
}

@Composable
private fun StudyBack(label: Int, back: () -> Unit) {
    TextButton(onClick = back, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(label)) }
}

@Composable
private fun AnswerReview(practice: SamplePracticeViewModel, subject: StudySubject?, back: () -> Unit) {
    LaunchedEffect(practice) { practice.loadReview() }
    val state by practice.review.collectAsStateWithLifecycle()
    val answers = state.forSubject(subject)
    var mistakesOnly by rememberSaveable { mutableStateOf(false) }
    var position by rememberSaveable { mutableIntStateOf(0) }
    Page(R.string.study_review, mistakesOnly to position) {
        StudyBack(subject?.title() ?: R.string.back_to_study, back)
        when {
            state.failed -> {
                Text(stringResource(R.string.practice_read_failed), color = MaterialTheme.colorScheme.error)
                TextButton(onClick = practice::loadReview) { Text(stringResource(R.string.retry)) }
            }
            answers == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
            answers.isEmpty() -> Text(stringResource(R.string.study_empty))
            else -> {
                Text(stringResource(R.string.study_review_note))
                val errors = answers.filterNot { it.correct }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !mistakesOnly,
                        onClick = { mistakesOnly = false; position = 0 },
                        label = { Text(stringResource(R.string.study_all, answers.size)) },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = mistakesOnly,
                        onClick = { mistakesOnly = true; position = 0 },
                        label = { Text(stringResource(R.string.study_wrong, errors.size)) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (errors.isNotEmpty()) {
                    Button(onClick = { practice.retryMistakes(subject) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.study_retry, errors.size))
                    }
                }
                val list = if (mistakesOnly) errors else answers
                if (list.isEmpty()) {
                    Text(stringResource(R.string.study_clean))
                } else {
                    val index = position.coerceIn(list.indices)
                    Text(stringResource(R.string.question_position, index + 1, list.size))
                    AnswerCard(list[index])
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { position = index - 1 },
                            enabled = index > 0,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) { Text(stringResource(R.string.study_prev)) }
                        if (list.size > 1) {
                            val last = index == list.lastIndex
                            Button(
                                onClick = { position = if (last) 0 else index + 1 },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) { Text(stringResource(if (last) R.string.study_first else R.string.study_next)) }
                        }
                    }
                }
                Text(stringResource(R.string.practice_disclaimer), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
internal fun AnswerCard(answer: ReviewAnswer) {
    val item = answer.question
    val copy = LocalResources.current.questionCopy(item)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val label = when (item) {
                is Drill -> item.set.topicTitle()
                is ClassroomCase -> item.round.title()
                else -> R.string.study_quick
            }
            Text(stringResource(label), color = MaterialTheme.colorScheme.primary)
            Text(copy.prompt, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.study_yours, copy.options[answer.selected]))
            Text(
                stringResource(if (answer.correct) R.string.answer_correct else R.string.answer_incorrect),
                color = if (answer.correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
            if (!answer.correct) Text(stringResource(R.string.drill_correct, copy.options[item.correctOption]))
            Text(copy.explanation)
            if (item is Drill) DrillReference(item)
            if (item is ClassroomCase) CaseReference(item)
        }
    }
}
