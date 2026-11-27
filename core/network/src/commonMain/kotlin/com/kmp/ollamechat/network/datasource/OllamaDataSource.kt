package com.kmp.ollamechat.network.datasource

import com.kmp.ollamechat.common.AppDispatchers
import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.domain.model.OllamaMessage
import com.kmp.ollamechat.domain.model.OllamaModel
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import com.kmp.ollamechat.network.client.OllamaModelClient
import com.kmp.ollamechat.network.client.OllamaServerConfig
import com.kmp.ollamechat.network.client.StreamOllamaClient
import com.kmp.ollamechat.network.client.mapper.toOllamaModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class OllamaDataSource(
    private val streamOllamaClient: StreamOllamaClient,
    private val ollamaModelClient: OllamaModelClient,
    private val ollamaServerConfig: OllamaServerConfig,
    private val dispatchers: AppDispatchers
) : OllamaRepository {
    override fun sendPrompt(ollamaMessages: List<OllamaMessage>, modelName: String): Flow<StreamOllamaEvent> {
            return streamOllamaClient.streamChat(
                serverUrl = ollamaServerConfig.getServerUrl(),
                ollamaMessages = ollamaMessages,
                modelId = modelName
            ).flowOn(dispatchers.io)
    }

    override suspend fun getModels(): Result<List<OllamaModel>> {
        return withContext(dispatchers.io) {
            ollamaModelClient.getModelsTag(
                ollamaServerConfig.getServerUrl()
            ).map { dto -> dto.map { it.toOllamaModel() } }
        }
    }
}
