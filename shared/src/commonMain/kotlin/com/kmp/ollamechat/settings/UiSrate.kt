package com.kmp.ollamechat.settings

import com.kmp.ollamechat.domain.model.AiModelInfo


sealed interface UiState {
    data class Success(val aiModelInfo: List<AiModelInfo>) : UiState
    object Loading : UiState
    data class Error(val ex: Throwable) : UiState
}