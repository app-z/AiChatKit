package com.kmp.aichatkit.network.client.mapper

import com.kmp.aichatkit.domain.model.OllamaMessage
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.AiSource
import com.kmp.aichatkit.domain.model.OllamaModelDto
import com.kmp.aichatkit.network.datasource.model.ChatMessageDto


internal fun OllamaMessage.toChatMessageDto(): ChatMessageDto {
    return ChatMessageDto(
        role = role, // "user", "assistant", "system"
        content = content,
//        thinking = thinking,
        imagePath = images
    )
}

internal fun List<OllamaMessage>.toChatMessageDtoList(): List<ChatMessageDto> {
    return map { it.toChatMessageDto() }
}


fun OllamaModelDto.toAiModel(): AiModelInfo {
    return AiModelInfo(
        aiSource = AiSource.Ollama,
        name = name,
        model = model,
        size = size,
        digest = digest,
        modifiedAt = modifiedAt
    )
}

fun AiModelInfo.toOllamaModelDto(): OllamaModelDto {
    return OllamaModelDto(
        name = name,
        model = model,
        size = size,
        digest = digest,
        modifiedAt = modifiedAt
    )
}
