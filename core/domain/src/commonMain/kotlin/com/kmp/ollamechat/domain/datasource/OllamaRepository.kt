package com.kmp.ollamechat.domain.datasource

import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow

interface OllamaRepository {
    fun sendPrompt(ollamaMessages: List<OllamaMessage>, modelName: String): Flow<StreamChatEvent>

    suspend fun getModels(): Result<List<AiModelInfo>>
}
