package org.example.project

import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.ollama.client.OllamaClient
import ai.koog.prompt.llm.OllamaModels
import ai.koog.prompt.params.LLMParams

class LLMClient {
    private val client = OllamaClient()
    suspend fun response(userPrompt: String): String {
        val promptDsl = prompt("prompt_name", LLMParams()) {
            system("You are a helpful assistant.")
            user(userPrompt)
        }
        val result = client.execute(
            prompt = promptDsl,
            model = OllamaModels.Meta.LLAMA_3_2
        )

        return result[0].content
    }
}