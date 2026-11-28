package com.kmp.ollamechat.domain.model

sealed interface StreamChatEvent {
    data class Thinking(val text: String) : StreamChatEvent
    data class Token(val text: String) : StreamChatEvent
    data class Done(val evalCount: Int?) : StreamChatEvent
    data class Error(val message: String, val cause: Throwable? = null) : StreamChatEvent
}
