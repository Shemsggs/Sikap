package com.sikap.reviewer.domain

import kotlinx.coroutines.flow.Flow

enum class PracticeTopic { Fraction, Summary, Assess, Plan, History, Wind }

enum class SampleItem(override val key: String, override val correctOption: Int, val topic: PracticeTopic) : PracticeQuestion {
    Fraction("fraction-v1", 1, PracticeTopic.Fraction),
    Reading("reading-v1", 2, PracticeTopic.Summary),
    Formative("formative-v1", 0, PracticeTopic.Assess),
    LearningOutcome("outcome-v1", 3, PracticeTopic.Plan),
    Evidence("evidence-v1", 3, PracticeTopic.Summary),
    Departure("departure-v1", 1, PracticeTopic.History),
    Witness("witness-v1", 2, PracticeTopic.History),
    Rainfall("rainfall-v1", 0, PracticeTopic.Wind),
    Forecast("forecast-v1", 3, PracticeTopic.Wind),
    Ratio("ratio-v1", 0, PracticeTopic.Fraction),
    Alignment("alignment-v1", 2, PracticeTopic.Plan),
    Feedback("feedback-v1", 1, PracticeTopic.Assess);

    companion object {
        fun forTopic(topic: PracticeTopic?) = entries.filter { topic == null || it.topic == topic }

        private val catalog by lazy { entries.associateBy { it.key } }

        fun find(key: String): PracticeQuestion? =
            catalog[key] ?: ClassroomCase.entries.firstOrNull { it.key == key } ?: DrillSet.find(key)

        fun restore(keys: List<String>?): List<PracticeQuestion> {
            // Sessions created before topic practice used the original four items.
            if (keys == null) return listOf(Fraction, Reading, Formative, LearningOutcome)
            return keys.map { find(it) ?: return emptyList() }
        }
    }

}

data class SampleAttempt(
    val runId: String,
    val item: PracticeQuestion,
    val option: Int,
    val answeredAtMillis: Long,
)

data class PracticeSummary(val answered: Int, val correct: Int)

interface SamplePracticeHistory {
    fun roundProgress(round: ClassroomRound): Flow<RoundProgress>
    val latestAnswers: Flow<List<ReviewAnswer>>
    val summary: Flow<PracticeSummary>
    suspend fun record(attempt: SampleAttempt): Int
}
