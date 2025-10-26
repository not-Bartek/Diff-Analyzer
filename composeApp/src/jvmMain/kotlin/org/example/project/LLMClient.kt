package org.example.project

import kotlinx.coroutines.delay

class LLMClient {
    suspend fun response(prompt: String): String {
        delay(2500)
        return "Okay you did some changes"
    }
}