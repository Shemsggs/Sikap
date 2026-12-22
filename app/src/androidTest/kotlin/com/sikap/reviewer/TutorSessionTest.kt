package com.sikap.reviewer

import androidx.test.platform.app.InstrumentationRegistry
import com.sikap.reviewer.data.AccountSessionStore
import com.sikap.reviewer.data.SupabaseAccounts
import com.sikap.reviewer.domain.AccountFailure
import com.sikap.reviewer.domain.Accounts
import com.sikap.reviewer.domain.StudyAccount
import com.sikap.reviewer.domain.Tutor
import com.sikap.reviewer.domain.TutorLanguage
import com.sikap.reviewer.domain.TutorRequest
import com.sikap.reviewer.ui.AccountViewModel
import com.sikap.reviewer.ui.TutorState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TutorSessionTest {
    @Test fun isolatesTurnsAndKeepsDraftOnQuotaFailure() = runBlocking(Dispatchers.Main) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val accounts = object : Accounts by SupabaseAccounts(AccountSessionStore(context)) {
            override val configured = true
            override suspend fun restore() = StudyAccount("learner@example.test")
            override suspend fun loadProfile() = null
            override suspend fun signOut() = true
        }
        val tutor = object : Tutor {
            override suspend fun ask(request: TutorRequest): String {
                assertEquals(TutorLanguage.Filipino, request.language)
                if (request.prompt == "limit") throw AccountFailure(AccountFailure.Reason.RateLimited)
                return "Answer ${request.prompt}"
            }
        }
        val model = AccountViewModel(accounts, tutor)
        model.setTutorLanguage(TutorLanguage.Filipino)
        repeat(5) {
            model.setTutorDraft("Question $it")
            model.askTutor()
        }
        assertEquals(4, model.state.value.tutor.turns.size)
        assertEquals("Answer Question 4", model.state.value.tutor.turns.first().answer)
        model.setTutorDraft("limit")
        model.askTutor()
        assertEquals(R.string.tutor_limit, model.state.value.tutor.error)
        assertEquals("limit", model.state.value.tutor.draft)
        model.signOut()
        assertNull(model.state.value.account)
        assertEquals(TutorState(), model.state.value.tutor)
    }
}
