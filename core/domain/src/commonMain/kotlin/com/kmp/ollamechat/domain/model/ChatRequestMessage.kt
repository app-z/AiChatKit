package com.kmp.ollamechat.domain.model

data class ChatRequestMessage(
    val id: Long = 0L,
    val role: ChatRole,
    val content: String,
)