package com.kmp.aichatkit.domain.usecase

import com.kmp.aichatkit.domain.model.AiSource

class SettingsUseCase {
    private var aiSource = AiSource.Ollama

    fun getCurrentAiSource() = aiSource

    fun setCurrentAiSource(aiSource: AiSource) {
        this.aiSource = aiSource
    }
}
