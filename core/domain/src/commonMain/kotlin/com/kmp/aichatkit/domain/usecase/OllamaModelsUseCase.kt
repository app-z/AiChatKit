package com.kmp.aichatkit.domain.usecase

import com.kmp.aichatkit.domain.datasource.CloudRuRepository
import com.kmp.aichatkit.domain.datasource.OllamaRepository
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.AiSource

class OllamaModelsUseCase(
    private val ollamaRepository: OllamaRepository,
    private val cloudRuRepository: CloudRuRepository
) {

    suspend fun getModels(
        aiSource: AiSource
    ) : Result<List<AiModelInfo>> {
        return when(aiSource) {
            AiSource.Ollama -> getOllamaModels()
            AiSource.CloudRu -> getCloudRuModels()
        }
    }

    private suspend fun getCloudRuModels() = cloudRuRepository.getModels()

    private suspend fun getOllamaModels() = ollamaRepository.getModels()
}
