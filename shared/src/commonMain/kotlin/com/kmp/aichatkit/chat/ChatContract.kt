package com.kmp.aichatkit.chat

import com.kmp.aichatkit.chat.model.ChatMessageUi

/**
 * Единое состояние экрана чата (MVI).
 */
data class ChatUiState(
    val isStreaming: Boolean = false,
    val messages: List<ChatMessageUi> = emptyList(),
    val title: String = "Chat"
)

/**
 * Разовые события (эффекты) от ViewModel к UI.
 */
sealed interface ChatEffect {
    data object NavigateBack : ChatEffect
}
