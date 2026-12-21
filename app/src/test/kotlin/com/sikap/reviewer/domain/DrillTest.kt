package com.sikap.reviewer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.sikap.reviewer.ui.AnswerReviewState

class DrillTest {
    @Test
    fun subjectReviewKeepsOnlyItsOwnDrills() {
        val math = ReviewAnswer(DrillSet.Fence.questions().first(), 0)
        val art = ReviewAnswer(DrillSet.Art.questions().first(), 1)
        val quick = ReviewAnswer(SampleItem.Fraction, 0)
        val review = AnswerReviewState(listOf(math, art, quick))
        assertEquals(listOf(math), review.forSubject(StudySubject.Math))
        assertEquals(listOf(math, art, quick), review.forSubject(null))
        assertEquals(emptyList<ReviewAnswer>(), review.forSubject(StudySubject.English))
    }

    @Test
    fun subjectLessonsCoverEachDrillExactlyOnce() {
        assertEquals(10, StudySubject.entries.count { !it.elementaryProfEd })
        assertEquals(5, StudySubject.entries.count { it.elementaryProfEd })
        val questions = StudySubject.entries.flatMap { subject ->
            assertTrue(subject.lessons.isNotEmpty())
            subject.questions().also { assertEquals(subject.questionCount, it.size) }
        }
        assertEquals(500, questions.size)
        assertEquals(DrillSet.entries.flatMap { it.questions() }.toSet(), questions.toSet())
    }

    @Test
    fun allSetsRestoreWithStableAnswers() {
        val bank = DrillSet.entries.flatMap { set ->
            set.questions().also { questions ->
                assertEquals((0..19).toSet(), questions.map { it.index }.toSet())
                assertEquals((0..3).toSet(), questions.map { it.correctOption }.toSet())
                assertEquals(questions, SampleItem.restore(questions.map { it.key }))
            }
        }
        assertEquals(500, bank.map { it.key }.distinct().size)
        assertEquals(300, bank.count { it.calculation == null })
        bank.forEach { item ->
            assertEquals((0..3).toSet(), item.order.toSet())
            assertEquals(1, (0..3).count(item::isCorrect))
            if (item.calculation == null) assertEquals(item.index / 5, item.order[item.correctOption])
        }
    }

    @Test
    fun checkEveryCalculationBySubstitution() {
        val bank = DrillSet.entries.flatMap { it.questions() }.filter { it.calculation != null }
        assertEquals(200, bank.size)
        bank.forEach { item ->
            val calc = requireNotNull(item.calculation)
            assertEquals(4, calc.options.distinct().size)
            val x = calc.options[item.order[item.correctOption]]
            val a = calc.inputs[0]
            val b = calc.inputs[1]
            val c = calc.inputs.getOrNull(2) ?: 0
            assertTrue(item.key, when (item.set) {
                DrillSet.Area -> x * 2 == a * b
                DrillSet.Fence -> x + c == 2 * a + 2 * b
                DrillSet.Equation -> a * x + b == c
                DrillSet.Unitcost -> a * x == b * c
                DrillSet.Discount -> x * 100 == a * (100 - b)
                DrillSet.Speed, DrillSet.Density -> x * b == a
                DrillSet.Mean -> x * 4 == calc.inputs.sum()
                DrillSet.Median -> calc.inputs.count { it > x } == 2 && calc.inputs.count { it < x } == 2
                DrillSet.Target -> x + a + b + c == 4 * calc.inputs.last()
                else -> false
            })
        }
    }
}
