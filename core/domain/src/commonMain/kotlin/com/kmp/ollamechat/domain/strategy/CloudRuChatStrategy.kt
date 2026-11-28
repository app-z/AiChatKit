package com.kmp.ollamechat.domain.strategy

import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.model.ChatRequestMessage
import com.kmp.ollamechat.domain.model.ChatRole
import com.kmp.ollamechat.domain.model.StreamChatEvent
import kotlinx.coroutines.flow.Flow

class CloudRuChatStrategy(
    private val cloudRuRepository: CloudRuRepository
) : ChatStrategy {
    override fun sendPrompt(
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamChatEvent> {

        return cloudRuRepository.sendPrompt(
            modelName = "GigaChat/GigaChat-2-Max",
            chatRequestMessages = listOf(
                ChatRequestMessage(
                    role = role,
                    content = content,
                )
            )
        )
    }
}

/*

val availableModels =  listOf(
    ModelOption("GigaChat 3 (10B)", "ai-sage/GigaChat3-10B-A1.8B"),
    ModelOption("GigaChat 2 Max", "GigaChat/GigaChat-2-Max"),
    ModelOption("DeepSeek V4 Pro", "deepseek-ai/DeepSeek-V4-Pro"),
    ModelOption("Qwen 3 Coder", "Qwen/Qwen3-Coder-Next"),
    ModelOption("GLM-4.7", "zai-org/GLM-4.7"),
    ModelOption("Kimi K2.6", "moonshotai/Kimi-K2.6"),
    ModelOption("MiniMax M2.5", "MiniMaxAI/MiniMax-M2.5")
)
*/