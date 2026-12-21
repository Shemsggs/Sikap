package com.sikap.reviewer.domain

import com.sikap.reviewer.ui.SamplePracticeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleBankTest {
    @Test
    fun allTopicsHaveTwoDistinctQuestions() {
        val all = SampleItem.forTopic(null)
        assertEquals(12, all.map { it.key }.distinct().size)
        assertEquals(all.toSet(), PracticeTopic.entries.flatMap {
            SampleItem.forTopic(it).also { items -> assertEquals(2, items.size) }
        }.toSet())
        all.forEach { item -> assertEquals(1, (0..3).count(item::isCorrect)) }
    }

    @Test
    fun oldSessionsKeepTheirOriginalKeysAndOrder() {
        assertEquals(
            listOf("fraction-v1", "reading-v1", "formative-v1", "outcome-v1"),
            SampleItem.restore(null).map { it.key },
        )
        assertTrue(SampleItem.restore(listOf("fraction-v1", "unknown")).isEmpty())
    }

    @Test
    fun scoresUsePinnedOrderAfterRestore() {
        val items = SampleItem.restore(listOf("witness-v1", "departure-v1"))
        val result = SamplePracticeState(items = items, submitted = listOf(2, 1))
        assertEquals(2, result.correct)
        assertEquals(null, result.item)
        assertEquals(1, result.copy(submitted = listOf(0, 1)).correct)
    }
}
