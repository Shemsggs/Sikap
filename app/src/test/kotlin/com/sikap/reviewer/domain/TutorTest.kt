package com.sikap.reviewer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TutorTest {
    @Test fun limitsMatchGateway() {
        val language = TutorLanguage.Taglish
        assertThrows(IllegalArgumentException::class.java) { TutorRequest("  ", language) }
        assertThrows(IllegalArgumentException::class.java) { TutorRequest("a".repeat(3001), language) }
        val prompt = "a".repeat(3000)
        assertNotEquals(TutorRequest(prompt, language).requestId, TutorRequest(prompt, language).requestId)
        assertEquals(listOf("en", "fil", "taglish"), TutorLanguage.entries.map { it.code })
    }
}
