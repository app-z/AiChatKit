package com.kmp.ollamechat.network.datasource

import com.kmp.aichatkit.common.AppDispatchers
import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.model.ChatRequestMessage
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.domain.model.StreamChatEvent
import com.kmp.ollamechat.network.client.CloudRuModelClient
import com.kmp.ollamechat.network.client.CloudRuStreamApiClient
import com.kmp.ollamechat.network.client.ServersConfig
import com.kmp.ollamechat.network.datasource.model.CloudRuChatMessageDto
import com.kmp.ollamechat.network.datasource.model.CloudRuChatRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import kotlin.Long

class CloudRuDataSource(
    private val cloudRuStreamApiClient: CloudRuStreamApiClient,
    private val cloudRuModelClient: CloudRuModelClient,
    private val serversConfig: ServersConfig,
    private val dispatchers: AppDispatchers
) : CloudRuRepository {
    override fun sendPrompt(
        modelName: String,
        chatRequestMessages: List<ChatRequestMessage>
    ): Flow<StreamChatEvent> {
        return cloudRuStreamApiClient.sendChatMessageStreaming(
            request = CloudRuChatRequestDto(
                model = modelName,
                stream = true,
                messages = chatRequestMessages.map { item ->
                    CloudRuChatMessageDto(
                        id = item.id,
                        role = item.role,
                        content = item.content
                    )
                }),
        ).flowOn(dispatchers.io)
    }

    override suspend fun getModels(): Result<List<AiModelInfo>> {
        return withContext(dispatchers.io) {
            cloudRuModelClient.getModelsTag(
                serverUrl = serversConfig.getCloudRuServerUrl()
            ).map { modelDtos ->
                modelDtos.map { modelDto ->
                    AiModelInfo(
                        aiSource = AiSource.CloudRu,
                        name = modelDto.id,
                        model = modelDto.id,
                        modifiedAt = formatCreatedTimestamp(modelDto.created),
                        size = -1,
                        digest = "",
                    )
                }
            }
        }
    }

    private fun formatCreatedTimestamp(createdSeconds: Long?): String {
        if (createdSeconds == null) return "—"
        val dt = Instant.fromEpochSeconds(createdSeconds)
            .toLocalDateTime(TimeZone.currentSystemDefault())
        return "${dt.date} ${dt.hour}:${dt.minute.toString().padStart(2, '0')}"
    }
}
