package com.kmp.ollamechat.domain.datasource

import com.kmp.ollamechat.domain.model.ChatRequestMessage
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import kotlinx.coroutines.flow.Flow

interface CloudRuRepository {
    fun sendPrompt(
        modelName: String,
        chatRequestMessages: List<ChatRequestMessage>
    ): Flow<StreamOllamaEvent>
}
