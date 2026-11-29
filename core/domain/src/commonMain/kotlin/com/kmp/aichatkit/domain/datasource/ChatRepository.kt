package com.kmp.aichatkit.domain.datasource

import com.kmp.aichatkit.domain.model.ChatRole
import com.kmp.aichatkit.domain.model.OllamaMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun updateMessage(chatMessage: OllamaMessage)

    suspend fun getMessages(): List<OllamaMessage>

    fun observeMessages(): Flow<List<OllamaMessage>>

    suspend fun insertMessage(
        role: ChatRole,
        thinking: String?,
        content: String,
        imagePath: List<String>
    ): Long

}