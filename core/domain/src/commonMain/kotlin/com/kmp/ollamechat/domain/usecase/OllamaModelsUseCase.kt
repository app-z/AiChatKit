package com.kmp.ollamechat.domain.usecase

import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource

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
