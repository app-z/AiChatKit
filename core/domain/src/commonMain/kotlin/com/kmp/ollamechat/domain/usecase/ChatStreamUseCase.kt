package com.kmp.ollamechat.domain.usecase

import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.domain.model.ChatRole
import com.kmp.ollamechat.domain.model.StreamChatEvent
import com.kmp.ollamechat.domain.strategy.ChatStrategy
import kotlinx.coroutines.flow.Flow

class ChatStreamUseCase(
    private val strategies: Map<AiSource, ChatStrategy>
) {
    fun sendPrompt(
        aiSource: AiSource,
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamChatEvent> {
        val strategy = strategies[aiSource]
            ?: error("No strategy for $aiSource")
        return strategy.sendPrompt(role, content, imageBytes, modelName)
    }
}
