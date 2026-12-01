package com.kmp.aichatkit.chat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmp.aichatkit.chat.model.ChatMessageUi
import com.kmp.aichatkit.domain.model.ChatRole

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ChatEffect.NavigateBack -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(modifier = Modifier.fillMaxWidth(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        text = state.title)
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onBackClicked() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) {
        ChatScreenContent(
            messages = state.messages,
            isStreaming = state.isStreaming,
            onSend = viewModel::send,
            onStop = viewModel::stop,
            onSpeak = viewModel::speak,
            modifier = modifier
        )
    }
}

@Composable
@Preview
fun ChatScreenContentPreview() {
    ChatScreenContent(
        messages = listOf(
            ChatMessageUi(
                id = 1,
                role = ChatRole.USER,
                content = "Как дела?",
                thinking = "",
                imageFile = null
            ),
            ChatMessageUi(
                id = 2,
                role = ChatRole.ASSISTANT,
                content = "Хорошо",
                thinking = "Что он спросил?",
                imageFile = null
            )
        ),
        isStreaming = true,
        onSend = { _, _ -> },
        onStop = {},
        onSpeak = {},
        modifier = Modifier
    )
}