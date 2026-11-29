package com.kmp.aichatkit.chat.model

import com.kmp.aichatkit.domain.model.OllamaMessage

fun OllamaMessage.toChatMessageUi(): ChatMessageUi {
    return ChatMessageUi(
        id = id,
        role = role,
        content = content,
        thinking = thinking,
        imageFile = null
    )
}
