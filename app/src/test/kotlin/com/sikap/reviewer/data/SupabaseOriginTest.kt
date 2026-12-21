package com.sikap.reviewer.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SupabaseOriginTest {
    @Test
    fun permitsHttpsOriginsAndRejectsCleartext() {
        assertEquals("https://project.supabase.co", supabaseOrigin("https://project.supabase.co/"))
        assertNull(supabaseOrigin("http://127.0.0.1:54321"))
        assertNull(supabaseOrigin("http://10.0.2.2:54321"))
    }

    @Test
    fun rejectsPathsAndEmbeddedCredentials() {
        listOf(
            "https://example.test/account",
            "https://user:pass@example.test",
            "https://example.test?scope=local",
            "https://example.test#token",
        ).forEach { assertNull(supabaseOrigin(it)) }
    }
}
