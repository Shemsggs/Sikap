package com.sikap.reviewer

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sikap.reviewer.data.AccountSessionStore
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountSessionStoreTest {
    @Test
    fun sessionIsEncryptedAndBoundToItsSupabaseOrigin() = runBlocking<Unit> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "account_session_test_${UUID.randomUUID()}"
        val preferences = context.getSharedPreferences(name, Context.MODE_PRIVATE)
        val store = AccountSessionStore(preferences)
        val payload = "synthetic-session-${UUID.randomUUID()}"
        try {
            store.write("https://first.example.test", payload)
            assertFalse(preferences.getString("session", "").orEmpty().contains(payload))
            assertEquals(payload, AccountSessionStore(preferences).read("https://first.example.test"))
            assertNull(store.read("https://second.example.test"))
            assertNull(store.read("https://first.example.test"))

            store.write("https://first.example.test", payload)
            store.clear()
            assertNull(AccountSessionStore(preferences).read("https://first.example.test"))
        } finally {
            context.deleteSharedPreferences(name)
        }
    }
}
