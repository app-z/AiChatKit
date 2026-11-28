package com.kmp.ollamechat.domain.strategy

import com.kmp.ollamechat.domain.model.ChatRole
import com.kmp.ollamechat.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow

interface ChatStrategy {
    fun sendPrompt(
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamChatEvent>
}
