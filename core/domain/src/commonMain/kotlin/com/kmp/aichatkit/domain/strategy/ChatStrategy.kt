package com.kmp.aichatkit.domain.strategy

import com.kmp.aichatkit.domain.model.ChatRole
import com.kmp.aichatkit.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow

interface ChatStrategy {
    fun sendPrompt(
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamChatEvent>
}
