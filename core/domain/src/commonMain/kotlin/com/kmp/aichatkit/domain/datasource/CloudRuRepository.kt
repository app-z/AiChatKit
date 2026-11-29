package com.kmp.aichatkit.domain.datasource

import com.kmp.aichatkit.domain.model.ChatRequestMessage
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow

interface CloudRuRepository {
    fun sendPrompt(
        modelName: String,
        chatRequestMessages: List<ChatRequestMessage>
    ): Flow<StreamChatEvent>

    suspend fun getModels(): Result<List<AiModelInfo>>

}
