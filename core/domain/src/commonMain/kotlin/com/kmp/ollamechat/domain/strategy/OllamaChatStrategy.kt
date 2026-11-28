package com.kmp.ollamechat.domain.strategy

import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.domain.model.ChatRole
import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow
import kotlin.io.encoding.Base64

class OllamaChatStrategy(
    private val ollamaRepository: OllamaRepository
) : ChatStrategy {
    override fun sendPrompt(
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamChatEvent> {
        val base64Image = imageBytes?.let { Base64.encode(it) }

        return ollamaRepository.sendPrompt(
            modelName = modelName,
            ollamaMessages = listOf(
                OllamaMessage(
                    role = role,
                    content = content,
                    images = if (base64Image == null) null else listOf(base64Image)
                )
            )
        )
    }
}
