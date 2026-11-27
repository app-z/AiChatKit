package com.kmp.ollamechat.domain.usecase

import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.domain.model.ChatRequestMessage
import com.kmp.ollamechat.domain.model.ChatRole
import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import kotlinx.coroutines.flow.Flow
import kotlin.io.encoding.Base64

class StreamUseCase(
    private val cloudRuRepository: CloudRuRepository,
    private val ollamaRepository: OllamaRepository
) {

    fun sendPrompt(
        aiSource: AiSource = AiSource.Ollama,
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ) = when(aiSource) {
        AiSource.Ollama -> sendPromptOllama(
            role,
            content,
            imageBytes,
            modelName
        )
        AiSource.CloudRu -> sendPromptCloudRu(
            role,
            content,
            imageBytes,
            modelName
        )
    }


    fun sendPromptOllama(
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamOllamaEvent> {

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

    fun sendPromptCloudRu(
        role: ChatRole,
        content: String,
        imageBytes: ByteArray?,
        modelName: String
    ): Flow<StreamOllamaEvent> {

        return cloudRuRepository.sendPrompt(
            modelName = "ai-sage/GigaChat3-10B-A1.8B",
            chatRequestMessages = listOf(
                ChatRequestMessage(
                    role = role,
                    content = content
//                    images = if (base64Image == null) null else listOf(base64Image)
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