package com.sikap.reviewer.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sikap.reviewer.R
import com.sikap.reviewer.domain.AccountFailure
import com.sikap.reviewer.domain.AccountFailure.Reason
import com.sikap.reviewer.domain.Accounts
import com.sikap.reviewer.domain.StudyAccount
import com.sikap.reviewer.domain.StudyProfile
import com.sikap.reviewer.domain.Tutor
import com.sikap.reviewer.domain.TutorLanguage
import com.sikap.reviewer.domain.TutorRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AccountForm { SignIn, SignUp, Confirm, Recovery, Reset }

data class TutorTurn(val question: String, val answer: String)

data class TutorState(
    val draft: String = "",
    val language: TutorLanguage = TutorLanguage.Taglish,
    val topic: Int? = null,
    val sending: Boolean = false,
    @field:StringRes val error: Int? = null,
    val turns: List<TutorTurn> = emptyList(),
)

data class AccountState(
    val configured: Boolean,
    val tutor: TutorState = TutorState(),
    val account: StudyAccount? = null,
    val form: AccountForm = AccountForm.SignIn,
    val profile: StudyProfileState = StudyProfileState(),
    val busy: Boolean = false,
    val restoreFailed: Boolean = false,
    @field:StringRes val message: Int? = null,
    @field:StringRes val error: Int? = null,
)

@HiltViewModel
class AccountViewModel @Inject constructor(private val accounts: Accounts, private val tutor: Tutor) : ViewModel() {
    private val stateFlow = MutableStateFlow(AccountState(accounts.configured))
    val state = stateFlow.asStateFlow()

    init {
        if (accounts.configured) restore()
    }

    fun restore() = execute(onFailure = { failure ->
        stateFlow.update { it.copy(restoreFailed = true, error = failure.messageResource()) }
    }) {
        val account = accounts.restore()
        stateFlow.update { it.copy(restoreFailed = false) }
        if (account != null) openAccount(account)
    }

    fun show(form: AccountForm) {
        if (!state.value.busy) stateFlow.update { it.copy(form = form, error = null, message = null) }
    }

    fun submit(email: String, password: String, code: String) = execute {
        when (state.value.form) {
            AccountForm.SignIn -> openAccount(accounts.signIn(email, password))
            AccountForm.SignUp -> {
                val account = accounts.signUp(email, password)
                if (account == null) advance(AccountForm.Confirm, R.string.account_confirmation_sent)
                else openAccount(account)
            }
            AccountForm.Confirm -> openAccount(accounts.confirm(email, code))
            AccountForm.Recovery -> {
                accounts.sendRecovery(email)
                advance(AccountForm.Reset, R.string.account_recovery_sent)
            }
            AccountForm.Reset -> {
                accounts.resetPassword(email, code, password)
                advance(AccountForm.SignIn, R.string.account_password_reset)
            }
        }
    }

    fun resend(email: String) = execute {
        accounts.resendConfirmation(email)
        advance(AccountForm.Confirm, R.string.account_confirmation_sent)
    }

    fun signOut() = execute {
        val revoked = accounts.signOut()
        stateFlow.value = AccountState(
            accounts.configured,
            busy = true,
            message = if (revoked) R.string.account_signed_out else R.string.account_signed_out_local,
        )
    }

    fun retryProfile() = execute { loadProfile() }

    fun setTutorDraft(text: String) {
        if (text.length <= TutorRequest.MAX_PROMPT) editTutor { copy(draft = text, error = null) }
    }

    fun setTutorLanguage(language: TutorLanguage) = editTutor { copy(language = language) }

    fun selectTopic(topic: Int?) = editTutor { copy(topic = topic, error = null) }

    fun clearTutor() = editTutor { TutorState(language = language) }

    private fun editTutor(change: TutorState.() -> TutorState) {
        stateFlow.update { if (it.tutor.sending) it else it.copy(tutor = it.tutor.change()) }
    }

    fun askTutor() {
        val current = state.value
        val draft = current.tutor
        if (current.account == null || current.busy || draft.draft.isBlank()) return
        val request = TutorRequest(draft.draft.trim(), draft.language)
        stateFlow.update { it.copy(tutor = draft.copy(sending = true, error = null)) }
        execute(onFailure = { failure ->
            if (failure.reason == Reason.Expired) {
                showFailure(failure)
            } else {
                val error = when (failure.reason) {
                    Reason.RateLimited -> R.string.tutor_limit
                    Reason.Unavailable -> R.string.tutor_offline
                    else -> R.string.tutor_failed
                }
                stateFlow.update { it.copy(tutor = draft.copy(error = error)) }
            }
        }) {
            val answer = tutor.ask(request)
            val turns = listOf(TutorTurn(request.prompt, answer)) + draft.turns.take(3)
            stateFlow.update { it.copy(tutor = draft.copy(draft = "", turns = turns, error = null)) }
        }
    }

    fun saveProfile(profile: StudyProfile) = execute(onFailure = { failure ->
        if (failure.reason == Reason.Expired) showFailure(failure)
        else stateFlow.update { it.copy(profile = it.profile.copy(saving = false, saveFailed = true), error = failure.messageResource()) }
    }) {
        stateFlow.update { it.copy(profile = it.profile.copy(saving = true, saveFailed = false)) }
        accounts.saveProfile(profile)
        stateFlow.update { it.copy(profile = StudyProfileState(profile = profile, loading = false)) }
    }

    private suspend fun openAccount(account: StudyAccount) {
        stateFlow.update { it.copy(account = account, profile = StudyProfileState()) }
        loadProfile()
    }

    private suspend fun loadProfile() {
        stateFlow.update { it.copy(profile = it.profile.copy(loading = true, readFailed = false)) }
        try {
            val profile = accounts.loadProfile()
            stateFlow.update { it.copy(profile = StudyProfileState(profile = profile, loading = false)) }
        } catch (failure: AccountFailure) {
            if (failure.reason == Reason.Expired) throw failure
            stateFlow.update { it.copy(profile = it.profile.copy(loading = false, readFailed = true), error = failure.messageResource()) }
        }
    }

    private fun advance(form: AccountForm, @StringRes message: Int) {
        stateFlow.update { it.copy(form = form, message = message) }
    }

    private fun execute(onFailure: (AccountFailure) -> Unit = ::showFailure, action: suspend () -> Unit) {
        if (!state.value.configured || state.value.busy) return
        stateFlow.update { it.copy(busy = true, error = null, message = null) }
        viewModelScope.launch {
            try {
                action()
            } catch (failure: AccountFailure) {
                onFailure(failure)
            } finally {
                stateFlow.update { it.copy(busy = false) }
            }
        }
    }

    private fun showFailure(failure: AccountFailure) {
        stateFlow.update {
            if (failure.reason == Reason.Expired && it.account != null) {
                AccountState(it.configured, busy = true, error = failure.messageResource())
            } else {
                it.copy(error = failure.messageResource())
            }
        }
    }
}

@StringRes
private fun AccountFailure.messageResource(): Int = when (reason) {
    Reason.Unavailable -> R.string.account_offline
    Reason.IncorrectCredentials -> R.string.account_credentials_invalid
    Reason.Unconfirmed -> R.string.account_unconfirmed
    Reason.InvalidCode -> R.string.account_code_invalid
    Reason.WeakPassword -> R.string.account_password_weak
    Reason.Expired -> R.string.account_session_expired
    Reason.RateLimited -> R.string.account_rate_limit
    Reason.Storage -> R.string.account_storage_failed
    Reason.Rejected -> R.string.account_request_failed
}
