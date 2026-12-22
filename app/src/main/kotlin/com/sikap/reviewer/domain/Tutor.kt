package com.sikap.reviewer.domain

import java.util.UUID

enum class TutorLanguage(val code: String) { English("en"), Filipino("fil"), Taglish("taglish") }

data class TutorRequest(
    val prompt: String,
    val language: TutorLanguage,
    val requestId: String = UUID.randomUUID().toString(),
) {
    init {
        require(prompt.isNotBlank() && prompt.length <= MAX_PROMPT)
    }

    companion object {
        const val MAX_PROMPT = 3000
        const val MAX_REPLY = 8000
    }
}

interface Tutor {
    suspend fun ask(request: TutorRequest): String
}
