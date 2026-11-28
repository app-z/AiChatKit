package com.kmp.ollamechat.domain.usecase

import com.kmp.ollamechat.domain.model.AiSource

class SettingsUseCase {
    private var aiSource = AiSource.Ollama

    fun getCurrentAiSource() = aiSource

    fun setCurrentAiSource(aiSource: AiSource) {
        this.aiSource = aiSource
    }
}
