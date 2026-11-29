package com.kmp.aichatkit.domain.usecase

import com.kmp.aichatkit.domain.model.AiSource
import com.kmp.aichatkit.domain.model.ChatRole
import com.kmp.aichatkit.domain.model.StreamChatEvent
import com.kmp.aichatkit.domain.strategy.ChatStrategy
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
