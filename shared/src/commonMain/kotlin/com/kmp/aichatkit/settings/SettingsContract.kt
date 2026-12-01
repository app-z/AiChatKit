package com.kmp.aichatkit.settings

import com.kmp.aichatkit.domain.model.AiSource

/**
 * Единое состояние экрана настроек (MVI).
 */
data class SettingsState(
    val uiState: UiState = UiState.Loading,
    val selectedAiSource: AiSource = AiSource.Ollama
)

/**
 * Разовые события (эффекты) от ViewModel к UI.
 */
sealed interface SettingsEffect {
    data object NavigateBack : SettingsEffect

    /** Разовое сообщение для снекбара. `message == null` -> показать fallback-строку. */
    data class ShowSnackbar(val message: String?) : SettingsEffect
}
