package com.sikap.reviewer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sikap.reviewer.domain.GuestStudyProfiles
import com.sikap.reviewer.domain.StudyProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudyProfileState(
    val profile: StudyProfile? = null,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val readFailed: Boolean = false,
    val saveFailed: Boolean = false,
)

@HiltViewModel
class StudyProfileViewModel @Inject constructor(
    private val repository: GuestStudyProfiles,
) : ViewModel() {
    private val mutableState = MutableStateFlow(StudyProfileState())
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
                repository.profile.collect { profile ->
                    mutableState.update { it.copy(profile = profile, loading = false) }
                }
            } catch (_: IOException) {
                mutableState.update { it.copy(readFailed = true, loading = false) }
            }
        }
    }

    fun save(profile: StudyProfile) {
        if (state.value.saving) return
        mutableState.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                repository.save(profile)
            } catch (_: IOException) {
                mutableState.update { it.copy(saveFailed = true) }
            } finally {
                mutableState.update { it.copy(saving = false) }
            }
        }
    }
}
