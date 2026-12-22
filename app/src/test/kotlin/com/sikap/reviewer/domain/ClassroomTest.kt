package com.sikap.reviewer.domain

import com.sikap.reviewer.ui.AnswerReviewState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassroomTest {
    @Test
    fun eachRoundHasThePlannedMixAndVersionedKeys() {
        val all = ClassroomRound.entries.flatMap { round ->
            val questions = round.questions
            assertEquals(10, questions.size)
            assertEquals(3, questions.count { it.kind == CaseKind.Concept })
            assertEquals(3, questions.count { it.kind == CaseKind.Principle })
            assertEquals(4, questions.count { it.kind == CaseKind.Action })
            assertEquals(questions, SampleItem.restore(questions.map { it.key }))
            assertTrue(questions.all { it.correctOption in 0..3 && it.key.endsWith("-v1") })
            questions
        }
        assertEquals(20, all.map { it.key }.distinct().size)
    }

    @Test
    fun reviewRespectsSubjectAndSavedAnswerOrder() {
        val round = ClassroomRound.Assessment
        val answers = round.questions.map { it.correctOption }
        assertFalse(RoundProgress(round, "run", answers.take(9)).complete)
        val done = RoundProgress(round, "run", answers)
        assertTrue(done.complete)
        assertEquals(10, done.correct)
        val review = AnswerReviewState(round.questions.map { ReviewAnswer(it, it.correctOption) })
        assertEquals(10, review.forSubject(StudySubject.Assessment)?.size)
        assertTrue(review.forSubject(StudySubject.Math).orEmpty().isEmpty())
    }
}
