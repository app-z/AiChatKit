package com.kmp.ollamechat.network.datasource.model

import com.kmp.ollamechat.domain.model.ChatRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class CloudRuChatMessageDto(
    @SerialName("id") val id: Long? = null,
    @SerialName("role") val role: ChatRole,
    @SerialName("content") val content: String
)

@Serializable
data class CloudRuChatRequestDto(
    @SerialName("model") val model: String,
    @SerialName("messages") val messages: List<CloudRuChatMessageDto>,
    @SerialName("stream") val stream: Boolean = false,
    @SerialName("max_tokens") val maxTokens: Int = 1000,
    @SerialName("temperature") val temperature: Double = 0.5
)

@Serializable
data class CloudRuChatResponseDto(
    @SerialName("id") val id: String?,
    @SerialName("model") val model: String?,
    @SerialName("choices") val choices: List<CloudRuChoiceDto>?
)

@Serializable
data class CloudRuChoiceDto(
    @SerialName("index") val index: Int?,
    @SerialName("message") val message: CloudRuChatMessageDto?,
    @SerialName("finish_reason") val finishReason: String?
)

@Serializable
data class CloudRuTranscriptionResponseDto(
    @SerialName("text") val text: String?
)
