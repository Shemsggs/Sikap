package com.sikap.reviewer.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class FlashcardScheduleTest {
    @Test
    fun missedCardReturnsTheNextDayAndEasyCardWaitsLonger() {
        val today = LocalDate.of(2027, 2, 28)
        val previous = FlashcardSchedule(10, today)
        val missed = FlashcardSchedule.afterReview(previous, FlashcardRating.Again, today)
        val easy = FlashcardSchedule.afterReview(previous, FlashcardRating.Easy, today)
        assertEquals(FlashcardSchedule(1, LocalDate.of(2027, 3, 1)), missed)
        assertEquals(FlashcardSchedule(30, today.plusDays(30)), easy)
    }

    @Test
    fun intervalIsBoundedAndFirstReviewReturnsSoon() {
        val today = LocalDate.of(2027, 1, 1)
        assertEquals(1, FlashcardSchedule.afterReview(null, FlashcardRating.Good, today).intervalDays)
        assertEquals(
            365,
            FlashcardSchedule.afterReview(FlashcardSchedule(365, today), FlashcardRating.Easy, today).intervalDays,
        )
    }
}
