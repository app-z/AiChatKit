package com.kmp.aichatkit.settings

import com.kmp.aichatkit.domain.model.AiModelInfo


sealed interface UiState {
    data class Success(val aiModelInfo: List<AiModelInfo>) : UiState
    object Loading : UiState
    data class Error(val ex: Throwable) : UiState
}