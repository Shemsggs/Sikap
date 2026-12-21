package com.sikap.reviewer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sikap.reviewer.domain.FlashcardRating
import com.sikap.reviewer.domain.FlashcardSchedule
import com.sikap.reviewer.domain.SampleItem
import com.sikap.reviewer.domain.SampleFlashcards
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FlashcardState(
    val schedule: Map<SampleItem, FlashcardSchedule>? = null,
    val saving: Boolean = false,
    val readFailed: Boolean = false,
    val saveFailed: Boolean = false,
)

@HiltViewModel
class FlashcardViewModel @Inject constructor(private val cards: SampleFlashcards) : ViewModel() {
    private val mutableState = MutableStateFlow(FlashcardState())
    val state = mutableState.asStateFlow()
    private var readJob: Job? = null

    fun load() {
        if (readJob?.isActive == true) return
        mutableState.update { it.copy(readFailed = false) }
        readJob = viewModelScope.launch {
            try {
                cards.schedule.collect { schedule ->
                    mutableState.update { it.copy(schedule = schedule) }
                }
            } catch (_: IOException) {
                mutableState.update { it.copy(readFailed = true) }
            }
        }
    }

    fun rate(item: SampleItem, rating: FlashcardRating, today: LocalDate) {
        if (state.value.saving) return
        mutableState.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                cards.review(item, rating, today)
            } catch (_: IOException) {
                mutableState.update { it.copy(saveFailed = true) }
            } finally {
                mutableState.update { it.copy(saving = false) }
            }
        }
    }
}
