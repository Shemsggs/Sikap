package com.sikap.reviewer.ui

import android.database.SQLException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sikap.reviewer.domain.PracticeSummary
import com.sikap.reviewer.domain.ClassroomCase
import com.sikap.reviewer.domain.ClassroomRound
import com.sikap.reviewer.domain.RoundProgress
import kotlinx.coroutines.flow.combine
import com.sikap.reviewer.domain.PracticeTopic
import com.sikap.reviewer.domain.DrillSet
import com.sikap.reviewer.domain.Drill
import com.sikap.reviewer.domain.PracticeQuestion
import com.sikap.reviewer.domain.ReviewAnswer
import com.sikap.reviewer.domain.StudySubject
import com.sikap.reviewer.domain.SampleAttempt
import com.sikap.reviewer.domain.SampleItem
import com.sikap.reviewer.domain.SamplePracticeHistory
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class SamplePracticeState(
    val runId: String? = null,
    val items: List<PracticeQuestion> = emptyList(),
    val submitted: List<Int> = emptyList(),
    val selected: Int? = null,
    val showRationale: Boolean = false,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
) {
    val position get() = submitted.size - if (showRationale) 1 else 0
    val item get() = items.getOrNull(position)
    val correct get() = submitted.indices.count { items[it].isCorrect(submitted[it]) }
    val round get() = ClassroomRound.entries.firstOrNull { runId?.startsWith(it.prefix) == true }
}

data class ClassroomState(val rounds: List<RoundProgress>? = null, val failed: Boolean = false)

data class PracticeProgressState(
    val summary: PracticeSummary? = null,
    val failed: Boolean = false,
)

data class AnswerReviewState(
    val answers: List<ReviewAnswer>? = null,
    val failed: Boolean = false,
) {
    fun forSubject(subject: StudySubject?): List<ReviewAnswer>? =
        if (subject == null) answers else answers?.filter { answer ->
            val item = answer.question
            (item is Drill && item.set in subject.lessons) || (item is ClassroomCase && item.subject == subject)
        }
}

@HiltViewModel
class SamplePracticeViewModel @Inject constructor(
    private val history: SamplePracticeHistory,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val mutableState = MutableStateFlow(
        restoreSession(),
    )

    private fun restoreSession(): SamplePracticeState {
        val items = SampleItem.restore(savedState.get<ArrayList<String>>("sampleKeys"))
        val answers = savedState.get<IntArray>("sampleSubmitted")?.toList().orEmpty()
        if (items.isEmpty() || answers.size > items.size) return SamplePracticeState()
        return SamplePracticeState(
            runId = savedState["sampleRunId"],
            items = items,
            submitted = answers,
            showRationale = answers.isNotEmpty() && savedState.get<Boolean>("sampleShowRationale") == true,
        )
    }
    val state = mutableState.asStateFlow()
    private val mutableProgress = MutableStateFlow(PracticeProgressState())
    val progress = mutableProgress.asStateFlow()
    private val mutableReview = MutableStateFlow(AnswerReviewState())
    val review = mutableReview.asStateFlow()
    private var reviewJob: Job? = null
    private val mutableClassroom = MutableStateFlow(ClassroomState())
    val classroom = mutableClassroom.asStateFlow()
    private var roundJob: Job? = null

    fun loadRounds() {
        roundJob?.cancel()
        mutableClassroom.value = ClassroomState()
        roundJob = viewModelScope.launch {
            try {
                combine(ClassroomRound.entries.map(history::roundProgress)) { it.toList() }
                    .collect { mutableClassroom.value = ClassroomState(rounds = it) }
            } catch (_: SQLException) {
                mutableClassroom.value = ClassroomState(failed = true)
            }
        }
    }

    fun openRound(progress: RoundProgress) {
        if (state.value.runId != null) return
        updateSession(
            SamplePracticeState(
                runId = progress.runId ?: progress.round.prefix + UUID.randomUUID(),
                items = progress.round.questions,
                submitted = progress.answers,
            ),
        )
    }

    fun loadReview() {
        if (reviewJob?.isActive == true) return
        mutableReview.value = AnswerReviewState()
        reviewJob = viewModelScope.launch {
            try {
                history.latestAnswers.collect { mutableReview.value = AnswerReviewState(answers = it) }
            } catch (_: SQLException) {
                mutableReview.value = AnswerReviewState(failed = true)
            }
        }
    }

    init {
        loadProgress()
    }

    fun loadProgress() {
        if (mutableProgress.value.summary != null) return
        mutableProgress.value = PracticeProgressState()
        viewModelScope.launch {
            try {
                history.summary.collect { mutableProgress.value = PracticeProgressState(summary = it) }
            } catch (_: SQLException) {
                mutableProgress.value = PracticeProgressState(failed = true)
            }
        }
    }

    fun start(topic: PracticeTopic? = null) {
        begin(SampleItem.forTopic(topic))
    }

    fun startDrill(set: DrillSet) = begin(set.questions())

    fun startSubject(subject: StudySubject) = begin(subject.questions())

    fun retryMistakes(subject: StudySubject?) =
        begin(review.value.forSubject(subject).orEmpty().filterNot { it.correct }.map { it.question })

    fun repeatSet() {
        val current = state.value
        if (current.runId != null && current.item == null && !current.saving) {
            val id = current.round?.prefix.orEmpty() + UUID.randomUUID()
            updateSession(SamplePracticeState(runId = id, items = current.items))
        }
    }

    private fun begin(items: List<PracticeQuestion>) {
        if (state.value.runId != null || items.isEmpty()) return
        updateSession(SamplePracticeState(runId = UUID.randomUUID().toString(), items = items))
    }

    fun select(option: Int) {
        mutableState.update { if (it.saving || it.showRationale || it.saveFailed) it else it.copy(selected = option) }
    }

    fun submit() {
        val current = state.value
        val option = current.selected ?: return
        val runId = current.runId ?: return
        val item = current.item ?: return
        if (current.saving || current.showRationale) return
        mutableState.value = current.copy(saving = true, saveFailed = false)
        viewModelScope.launch {
            try {
                val recorded = history.record(SampleAttempt(runId, item, option, System.currentTimeMillis()))
                updateSession(current.copy(submitted = current.submitted + recorded, showRationale = true, saveFailed = false))
            } catch (_: SQLException) {
                mutableState.value = current.copy(saveFailed = true)
            }
        }
    }

    fun next() {
        val current = state.value
        if (!current.showRationale) return
        updateSession(current.copy(selected = null, showRationale = false))
    }

    fun close() {
        if (!state.value.saving) updateSession(SamplePracticeState())
    }

    private fun updateSession(state: SamplePracticeState) {
        savedState["sampleRunId"] = state.runId
        savedState["sampleKeys"] = ArrayList(state.items.map { it.key })
        savedState["sampleSubmitted"] = state.submitted.toIntArray()
        savedState["sampleShowRationale"] = state.showRationale
        mutableState.value = state
    }
}
