package com.kmp.aichatkit.domain.datasource

import com.kmp.aichatkit.domain.model.OllamaMessage
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow

interface OllamaRepository {
    fun sendPrompt(ollamaMessages: List<OllamaMessage>, modelName: String): Flow<StreamChatEvent>

    suspend fun getModels(): Result<List<AiModelInfo>>
}
