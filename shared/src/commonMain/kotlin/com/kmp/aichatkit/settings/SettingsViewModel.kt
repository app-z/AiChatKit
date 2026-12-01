package com.kmp.aichatkit.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.aichatkit.Logger
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.AiSource
import com.kmp.aichatkit.domain.usecase.LocalDbUseCase
import com.kmp.aichatkit.domain.usecase.OllamaModelsUseCase
import com.kmp.aichatkit.domain.usecase.SettingsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val ollamaModelsUseCase: OllamaModelsUseCase,
    private val localDbUseCase: LocalDbUseCase,
    private val settingsUseCase: SettingsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        SettingsState(selectedAiSource = settingsUseCase.getCurrentAiSource())
    )
    val state = _state.asStateFlow()

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {

            if (localDbUseCase.getModelList(_state.value.selectedAiSource).isEmpty()) {
                requestOllamaModels(_state.value.selectedAiSource)
            }

            localDbUseCase.observeModelList().collect { aiModels ->
                Logger.d(aiModels.joinToString(separator = "\n") { it.name })
                val currentModels = aiModels.filter { it.aiSource == _state.value.selectedAiSource }
                _state.update { it.copy(uiState = UiState.Success(currentModels)) }

                if (currentModels.isNotEmpty() && !currentModels.any { it.isSelected }) {
                    localDbUseCase.selectModel(currentModels.first().name)
                }
            }
        }
    }

    fun requestOllamaModels(source: AiSource) {
        viewModelScope.launch {
            _state.update { it.copy(uiState = UiState.Loading) }

            val ollamaModelsTag = ollamaModelsUseCase.getModels(source)
            ollamaModelsTag.onSuccess { models ->
                localDbUseCase.updateModelList(models)
            }

            ollamaModelsTag.onFailure { throwable ->
                _state.update { it.copy(uiState = UiState.Error(throwable)) }
                _effects.trySend(SettingsEffect.ShowSnackbar(throwable.message))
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
        _state.update { it.copy(selectedAiSource = settingsUseCase.getCurrentAiSource()) }
    }

    fun onBackClicked() {
        _effects.trySend(SettingsEffect.NavigateBack)
    }
}
