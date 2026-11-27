package com.kmp.ollamechat.network.datasource

import com.kmp.ollamechat.common.AppDispatchers
import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.model.ChatRequestMessage
import com.kmp.ollamechat.domain.model.StreamOllamaEvent
import com.kmp.ollamechat.network.client.CloudRuStreamApiClient
import com.kmp.ollamechat.network.datasource.model.CloudRuChatMessageDto
import com.kmp.ollamechat.network.datasource.model.CloudRuChatRequestDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class CloudRuDataSource(
    private val cloudRuStreamApiClient: CloudRuStreamApiClient,
    private val dispatchers: AppDispatchers
) : CloudRuRepository {
    override fun sendPrompt(
        modelName: String,
        chatRequestMessages: List<ChatRequestMessage>
    ): Flow<StreamOllamaEvent> {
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
}
