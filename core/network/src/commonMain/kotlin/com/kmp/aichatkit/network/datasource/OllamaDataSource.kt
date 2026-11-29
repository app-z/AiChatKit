package com.kmp.aichatkit.network.datasource

import com.kmp.aichatkit.common.AppDispatchers
import com.kmp.aichatkit.domain.datasource.OllamaRepository
import com.kmp.aichatkit.domain.model.OllamaMessage
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.StreamChatEvent
import com.kmp.aichatkit.network.client.OllamaModelClient
import com.kmp.aichatkit.network.client.ServersConfig
import com.kmp.aichatkit.network.client.StreamOllamaClient
import com.kmp.aichatkit.network.client.mapper.toAiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class OllamaDataSource(
    private val streamOllamaClient: StreamOllamaClient,
    private val ollamaModelClient: OllamaModelClient,
    private val serversConfig: ServersConfig,
    private val dispatchers: AppDispatchers
) : OllamaRepository {
    override fun sendPrompt(ollamaMessages: List<OllamaMessage>, modelName: String): Flow<StreamChatEvent> {
            return streamOllamaClient.streamChat(
                serverUrl = serversConfig.getOllamaServerUrl(),
                ollamaMessages = ollamaMessages,
                modelId = modelName
            ).flowOn(dispatchers.io)
    }

    override suspend fun getModels(): Result<List<AiModelInfo>> {
        return withContext(dispatchers.io) {
            ollamaModelClient.getModelsTag(
                serversConfig.getOllamaServerUrl()
            ).map { dto -> dto.map { it.toAiModel() } }
        }
    }
}
