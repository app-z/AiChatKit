package com.kmp.aichatkit.chat

import aichatkit.shared.generated.resources.Res
import aichatkit.shared.generated.resources.describe_picture
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.aichatkit.Logger
import com.kmp.aichatkit.chat.model.ChatMessageUi
import com.kmp.aichatkit.chat.model.toChatMessageUi
import com.kmp.aichatkit.domain.model.ChatRole
import com.kmp.aichatkit.domain.model.StreamChatEvent
import com.kmp.aichatkit.domain.usecase.ChatStreamUseCase
import com.kmp.aichatkit.domain.usecase.LocalDbUseCase
import com.kmp.aichatkit.domain.usecase.SettingsUseCase
import com.kmp.aichatkit.util.ChatImageStorage
import com.kmp.aichatkit.util.TextSpeaker
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import prepareImageForOllama

class ChatViewModel(
    private val chatStreamUseCase: ChatStreamUseCase,
    private val localDbUseCase: LocalDbUseCase,
    private val chatImageStorage: ChatImageStorage,
    private val messageUpdateStrategy: MessageUpdateStrategy,
    private val settingsUseCase: SettingsUseCase,
    private val textSpeaker: TextSpeaker,
) : ViewModel() {
    private val _isStreaming = MutableStateFlow(false)

    private val _titleNameFlow = MutableStateFlow("Chat")

    private val _effects = Channel<ChatEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val _isSpeaking = MutableStateFlow(false)
    private var streamJob: Job? = null

    private val dbMessagesFlow: Flow<List<ChatMessageUi>> = localDbUseCase.observeMessages()
        .map { db ->
            db.map { item ->
                ChatMessageUi(
                    id = item.id,
                    role = item.role,
                    content = item.content,
                    thinking = item.thinking,
                    imageFile = chatImageStorage.getImageFile(item.images?.firstOrNull())
                )
            }
        }

    private val messagesFlow: StateFlow<List<ChatMessageUi>> = combine(
        dbMessagesFlow
            .conflate(),
        messageUpdateStrategy.currentMessage
            .onStart {
                emit(null) // start emit list first for of combine
            }
    ) { dbUi, current ->
        if (current == null) {
            dbUi
        } else {
            val currentUi = current.toChatMessageUi().copy(
                imageFile = chatImageStorage.getImageFile(current.images?.firstOrNull())
            )
            dbUi.filterNot { it.id == currentUi.id } + currentUi
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val state: StateFlow<ChatUiState> = combine(
        _isStreaming,
        messagesFlow,
        _titleNameFlow
    ) { isStreaming, messages, title ->
        ChatUiState(
            isStreaming = isStreaming,
            messages = messages,
            title = title
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChatUiState(title = _titleNameFlow.value)
    )

    init {
        viewModelScope.launch {
            localDbUseCase.getSelectedModel()?.let { model ->
                _titleNameFlow.emit(
                    "${settingsUseCase.getCurrentAiSource()} : ${model.name}"
                )
            }
        }
    }

    fun send(text: String, file: PlatformFile?) {

        streamJob?.cancel()
        _isStreaming.value = true
        messageUpdateStrategy.clean()

        streamJob = viewModelScope.launch(Dispatchers.Main.immediate) {
            val prompt = if (text.isBlank() && file != null)
                getString(Res.string.describe_picture) else text

            val imageName = file?.let { chatImageStorage.saveImage(it.readBytes()) }

            localDbUseCase.insertUserMessage(
                content = prompt,
                imagePath = if (imageName.isNullOrEmpty()) emptyList() else listOf(imageName)
            )

            val assistantMessageId = localDbUseCase.insertAssistantMessage(
                content = ""
            )

            streamAssistantResponse(
                messageId = assistantMessageId,
                prompt = prompt,
                file = file
            )
        }
    }


    private suspend fun streamAssistantResponse(
        messageId: Long,
        prompt: String,
        file: PlatformFile?
    ) {

        if(localDbUseCase.getSelectedModel()?.model.isNullOrEmpty()) {
            // TODO: Show Error!!!
            return
        }

        try {
            chatStreamUseCase.sendPrompt(
                aiSource = settingsUseCase.getCurrentAiSource(),
                role = ChatRole.USER,
                content = prompt,
                modelName = localDbUseCase.getSelectedModel()?.model!!,
                imageBytes = file?.prepareImageForOllama()
            ).collect { event ->
                when (event) {
                    is StreamChatEvent.Token -> {

                        messageUpdateStrategy.updateContent(
                            messageId = messageId,
                            content = event.text
                        )
                    }

                    is StreamChatEvent.Thinking -> {

                        messageUpdateStrategy.updateThinking(
                            messageId = messageId,
                            thinking = event.text
                        )
                    }

                    is StreamChatEvent.Error -> {
                        localDbUseCase.insertSystemMessage(
                            content = "Ошибка: ${event.message}"
                        )
                        Logger.d(event.message)
                    }

                    is StreamChatEvent.Done -> Unit
                }
            }
        } finally {
            _isStreaming.value = false
            messageUpdateStrategy.saveLastWordToDbAndClean(
                messageId = messageId
            )
        }
    }

    fun speak(tts: String) {
        if (_isSpeaking.value) {
            textSpeaker.stop()
            _isSpeaking.value = false
            return
        }

        if (tts.isBlank()) return

        textSpeaker.speak(tts)
        _isSpeaking.value = true
    }

    fun stop() {
        streamJob?.cancel()
    }

    fun onBackClicked() {
        _effects.trySend(ChatEffect.NavigateBack)
    }

    override fun onCleared() {
        streamJob?.cancel()
        textSpeaker.shutdown()
        super.onCleared()
    }
}
