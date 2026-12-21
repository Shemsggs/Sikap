package com.sikap.reviewer

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sikap.reviewer.data.PracticeDatabase
import com.sikap.reviewer.data.RoomSamplePracticeHistory
import com.sikap.reviewer.domain.PracticeSummary
import com.sikap.reviewer.domain.SampleAttempt
import com.sikap.reviewer.domain.SampleItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PracticeDatabaseTest {
    @Test
    fun retryReturnsOriginalAttemptAndCountsItOnce() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, PracticeDatabase::class.java).build()
        try {
            val history = RoomSamplePracticeHistory(database)
            val attempt = SampleAttempt("test-run", SampleItem.Fraction, 1, 1234)
            assertEquals(1, history.record(attempt))
            assertEquals(1, history.record(attempt.copy(option = 0)))
            assertEquals(PracticeSummary(1, 1), history.summary.first())
            assertEquals(1, history.latestAnswers.first().single().selected)
            history.record(attempt.copy(runId = "second", option = 0))
            assertEquals(false, history.latestAnswers.first().single().correct)
            history.record(attempt.copy(runId = "third"))
            assertEquals(true, history.latestAnswers.first().single().correct)
            assertEquals(PracticeSummary(3, 2), history.summary.first())
        } finally {
            database.close()
        }
    }
}
