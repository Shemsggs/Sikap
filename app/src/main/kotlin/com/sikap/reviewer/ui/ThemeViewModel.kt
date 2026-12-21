package com.sikap.reviewer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sikap.reviewer.domain.ThemeMode
import com.sikap.reviewer.domain.ThemePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ThemeUiState(
    val mode: ThemeMode = ThemeMode.System,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val readFailed: Boolean = false,
    val saveFailed: Boolean = false,
)

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val preferences: ThemePreferences,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ThemeUiState())
    val state = mutableState.asStateFlow()
    private var readJob: Job? = null

    init {
        retry()
    }

    fun retry() {
        readJob?.cancel()
        mutableState.update { it.copy(loading = true, readFailed = false) }
        readJob = viewModelScope.launch {
            try {
                preferences.theme.collect { mode ->
                    mutableState.update { it.copy(mode = mode, loading = false) }
                }
            } catch (_: IOException) {
                mutableState.update { it.copy(loading = false, readFailed = true) }
            }
        }
    }

    fun select(mode: ThemeMode) {
        val current = state.value
        if (current.loading || current.saving || current.readFailed || mode == current.mode) return
        mutableState.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                preferences.saveTheme(mode)
            } catch (_: IOException) {
                mutableState.update { it.copy(saveFailed = true) }
            } finally {
                mutableState.update { it.copy(saving = false) }
            }
        }
    }
}
