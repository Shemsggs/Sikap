package com.sikap.reviewer

import com.sikap.reviewer.data.parseTutorReply
import com.sikap.reviewer.domain.AccountFailure
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TutorResponseTest {
    @Test fun acceptsOnlyBoundedTextWithoutUnverifiedCitations() {
        val body = JSONObject().put("citations", JSONArray())
        assertEquals("Example", parseTutorReply(body.put("reply", " Example ")))
        for (invalid in listOf(42, " ", "x".repeat(8001))) {
            assertThrows(AccountFailure::class.java) { parseTutorReply(body.put("reply", invalid)) }
        }
        body.put("reply", "Example").put("citations", JSONArray().put("invented"))
        assertThrows(AccountFailure::class.java) { parseTutorReply(body) }
    }
}
