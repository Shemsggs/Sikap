package com.sikap.reviewer

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sikap.reviewer.data.AccountSessionStore
import com.sikap.reviewer.data.SupabaseAccounts
import com.sikap.reviewer.domain.ExamProfile
import com.sikap.reviewer.domain.StudyProfile
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountIntegrationTest {
    @Test
    fun testAccountsRestoreAndSyncTheirOwnProfiles() = runBlocking<Unit> {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val arguments = InstrumentationRegistry.getArguments()
        assumeTrue(BuildConfig.DEBUG && BuildConfig.SUPABASE_URL.startsWith("https://"))
        val firstEmail = arguments.getString("firstEmail")
        val firstPassword = arguments.getString("firstPassword")
        val secondEmail = arguments.getString("secondEmail")
        val secondPassword = arguments.getString("secondPassword")
        assumeTrue(listOf(firstEmail, firstPassword, secondEmail, secondPassword).all { !it.isNullOrBlank() })
        assumeTrue(!firstEmail.equals(secondEmail, ignoreCase = true))
        val store = AccountSessionStore(instrumentation.targetContext)
        val first = SupabaseAccounts(store)
        val restored = SupabaseAccounts(store)
        try {
            first.signIn(checkNotNull(firstEmail), checkNotNull(firstPassword))
            val profile = StudyProfile(ExamProfile.Beced, null, 70)
            first.saveProfile(profile)
            assertEquals(firstEmail, restored.restore()?.email)
            assertEquals(profile, restored.loadProfile())
            assertTrue(restored.signOut())
            assertNull(SupabaseAccounts(store).restore())

            restored.signIn(checkNotNull(secondEmail), checkNotNull(secondPassword))
            restored.saveProfile(StudyProfile(ExamProfile.BsedMath, null, 30))
            assertTrue(restored.signOut())
            restored.signIn(firstEmail, firstPassword)
            assertEquals(profile, restored.loadProfile())
        } finally {
            restored.signOut()
        }
    }
}
