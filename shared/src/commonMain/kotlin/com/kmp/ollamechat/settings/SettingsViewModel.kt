package com.kmp.ollamechat.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.aichatkit.Logger
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.domain.usecase.LocalDbUseCase
import com.kmp.ollamechat.domain.usecase.OllamaModelsUseCase
import com.kmp.ollamechat.domain.usecase.SettingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val ollamaModelsUseCase: OllamaModelsUseCase,
    private val localDbUseCase: LocalDbUseCase,
    private val settingsUseCase: SettingsUseCase
) : ViewModel() {

    private val _ollamaModelsTagFlow = MutableStateFlow<UiState>(UiState.Loading)

    val ollamaModelsTagFlow = _ollamaModelsTagFlow.asStateFlow()

    private val _selectedAiSource = MutableStateFlow(AiSource.Ollama)
    val selectedAiSource = _selectedAiSource.asStateFlow()

    init {

        _selectedAiSource.value = settingsUseCase.getCurrentAiSource()

        viewModelScope.launch {

            if (localDbUseCase.getModelList(selectedAiSource.value).isEmpty()) {
                requestOllamaModels(selectedAiSource.value)
            }

            localDbUseCase.observeModelList().collect { aiModels ->
                Logger.d(aiModels.joinToString(separator = "\n") { it.name })
                val currentModels = aiModels.filter { it.aiSource == selectedAiSource.value }
                _ollamaModelsTagFlow.emit(UiState.Success(currentModels))

                if (currentModels.isNotEmpty() && !currentModels.any { it.isSelected }) {
                    localDbUseCase.selectModel(currentModels.first().name)
                }
            }
        }
    }

    fun requestOllamaModels(source: AiSource) {
        viewModelScope.launch {
            _ollamaModelsTagFlow.emit(UiState.Loading)

            val ollamaModelsTag = ollamaModelsUseCase.getModels(source)
            ollamaModelsTag.onSuccess { models ->
                localDbUseCase.updateModelList(models)
            }

            ollamaModelsTag.onFailure { throwable ->
                _ollamaModelsTagFlow.emit(UiState.Error(throwable))
            }
        }
    }

    fun onModelUpdateClick(model: AiModelInfo) {
        Logger.d(model.model)
        viewModelScope.launch {
            localDbUseCase.selectModel(model.model)
        }
    }

    fun setSelectedAiSource(source: AiSource) {
        settingsUseCase.setCurrentAiSource(source)
        _selectedAiSource.value = settingsUseCase.getCurrentAiSource()
    }
}
