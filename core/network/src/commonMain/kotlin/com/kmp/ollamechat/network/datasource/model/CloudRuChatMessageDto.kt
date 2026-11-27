package com.kmp.ollamechat.network.datasource.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


// data: {"id":"chatcmpl-b7c68db9-3e46-411f-b312-20952935a60b",
// "object":"chat.completion.chunk",
// "created":1795644704,
// "model":"ai-sage/GigaChat3-10B-A1.8B",
// "choices":[{"index":0,"delta":{"role":"assistant","content":""},
// "logprobs":null,"finish_reason":null}],
// "usage":{"prompt_tokens":992,"total_tokens":992,"completion_tokens":0},
// "prompt_token_ids":null,"prompt_text":null}


@Serializable
data class StreamChatResponseDto(
    val id: String? = null,
    @SerialName("object") val objectType: String? = null,
    val created: Long? = null,
    val model: String? = null,
    val choices: List<StreamChoiceDto> = emptyList(),
    val usage: UsageDto? = null
)

@Serializable
data class StreamChoiceDto(
    val index: Int = 0,
    val delta: StreamDeltaDto? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class StreamDeltaDto(
    val role: String? = null,
    @SerialName("content") val content: String? = null,
    @SerialName("reasoning_content") val reasoningContent: String? = null
)

@Serializable
data class UsageDto(
    @SerialName("prompt_tokens") val promptTokens: Int? = null,
    @SerialName("total_tokens") val totalTokens: Int? = null,
    @SerialName("completion_tokens") val completionTokens: Int? = null
)