package com.sikap.reviewer.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface SampleFlashcards {
    val schedule: Flow<Map<SampleItem, FlashcardSchedule>>
    suspend fun review(item: SampleItem, rating: FlashcardRating, today: LocalDate)
}

enum class FlashcardRating { Again, Hard, Good, Easy }

data class FlashcardSchedule(val intervalDays: Int, val due: LocalDate) {
    init {
        require(intervalDays in 1..365)
    }

    companion object {
        fun afterReview(previous: FlashcardSchedule?, rating: FlashcardRating, today: LocalDate): FlashcardSchedule {
            val previousInterval = previous?.intervalDays ?: 0
            val interval = when (rating) {
                FlashcardRating.Again -> 1
                FlashcardRating.Hard -> (previousInterval * 1.2).toInt().coerceAtLeast(1)
                FlashcardRating.Good -> if (previousInterval == 0) 1 else (previousInterval * 2).coerceAtLeast(3)
                FlashcardRating.Easy -> (previousInterval * 3).coerceAtLeast(4)
            }.coerceAtMost(365)
            return FlashcardSchedule(interval, today.plusDays(interval.toLong()))
        }
    }
}
