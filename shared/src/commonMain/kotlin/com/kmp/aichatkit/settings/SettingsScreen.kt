package com.kmp.aichatkit.settings

import aichatkit.shared.generated.resources.Res
import aichatkit.shared.generated.resources.models
import aichatkit.shared.generated.resources.settings
import aichatkit.shared.generated.resources.unknown_error
import aichatkit.shared.generated.resources.update_models
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmp.aichatkit.domain.model.AiModelInfo
import com.kmp.aichatkit.domain.model.AiSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        effects = viewModel.effects,
        onBack = onBack,
        onBackClicked = viewModel::onBackClicked,
        onRequestOllamaModels = viewModel::requestOllamaModels,
        onModelUpdateClick = viewModel::onModelUpdateClick,
        onSourceSelected = viewModel::setSelectedAiSource
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    state: SettingsState,
    effects: Flow<SettingsEffect> = emptyFlow(),
    onBack: () -> Unit = {},
    onBackClicked: () -> Unit = {},
    onRequestOllamaModels: (AiSource) -> Unit = {},
    onModelUpdateClick: (AiModelInfo) -> Unit = {},
    onSourceSelected: (AiSource) -> Unit = {}
) {
    val selectedSource = state.selectedAiSource
    val modelsState = state.uiState

    val listState = rememberLazyListState()

    val snackbarHostState = remember { SnackbarHostState() }

    val unknownError = stringResource(Res.string.unknown_error)

    var isDropdownExpanded by remember { mutableStateOf(false) }

    val aiSources = listOf(AiSource.Ollama, AiSource.CloudRu)

    LaunchedEffect(Unit) {
        effects.collect { effect ->
            when (effect) {
                SettingsEffect.NavigateBack -> onBack()

                is SettingsEffect.ShowSnackbar -> launch {
                    snackbarHostState.showSnackbar(
                        message = effect.message ?: unknownError,
                        duration = SnackbarDuration.Long
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                Button(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    onClick = { onRequestOllamaModels(selectedSource) }
                ) {
                    Text(text = stringResource(Res.string.update_models))
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 8.dp),
                        text = stringResource(Res.string.models),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        onClick = { isDropdownExpanded = true }) {
                        Text(
                            text = selectedSource.displayName,
                            modifier = Modifier.padding(4.dp)
                        )
                    }

                    DropdownMenuPopup(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier.widthIn(max = 300.dp),
                        popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(
                            MenuAnchorPosition.End
                        )
                    ) {
                        DropdownMenuGroup(shapes = MenuDefaults.groupShapes()) {
                            aiSources.forEachIndexed { index, source ->
                                SelectableDropdownMenuItem(
                                    modifier = Modifier,
                                    selected = selectedSource == source,
                                    onClick = {
                                        onSourceSelected(source)
                                        isDropdownExpanded = false
                                        onRequestOllamaModels(source)
                                    },
                                    text = { Text(source.displayName) },
                                    shapes = MenuDefaults.itemShape(
                                        index,
                                        aiSources.size
                                    )
                                )
                            }
                        }
                    }
                }

                when (modelsState) {
                    UiState.Loading -> {
                        LaunchedEffect(Unit) {
                            listState.scrollToItem(0)
                        }

                        ProgressIndicator()
                    }

                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = modelsState.ex.message ?: unknownError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(
                                modifier = Modifier.padding(top = 8.dp),
                                onClick = { onRequestOllamaModels(selectedSource) }
                            ) {
                                Text(stringResource(Res.string.update_models))
                            }
                        }
                    }

                    is UiState.Success -> {
                        ModelListScreen(
                            modelsState.aiModelInfo,
                            listState,
                            onModelClick = onModelUpdateClick
                        )
                    }
                }
            }

        }
    }
}


@Composable
fun ModelListScreen(
    itemsModels: List<AiModelInfo>,
    listState: LazyListState,
    onModelClick: (model: AiModelInfo) -> Unit
) {

    Column(modifier = Modifier.fillMaxSize()) {

        val shape = RoundedCornerShape(16.dp)

        LazyColumn(
            modifier = Modifier
                .padding(top = 12.dp)
                .clip(shape)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = shape
                ),
            state = listState
        ) {
            items(
                items = itemsModels,
                key = { model -> model.name }
            ) { model ->
                val onClick = remember(model, onModelClick) { { onModelClick(model) } }
                ModelItem(
                    model = model,
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(300),
                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ),
                    onModelClick = onClick
                )
            }
        }
    }
}


@Composable
fun ModelItem(
    modifier: Modifier,
    model: AiModelInfo,
    onModelClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onModelClick.invoke() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = model.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Checkbox(
            checked = model.isSelected,
            onCheckedChange = null,
            modifier = Modifier
                .padding(start = 12.dp)
                .size(24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProgressIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LoadingIndicator()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
@Preview
fun SettingsScreenPreview() {
    SettingsScreen(
        state = SettingsState(
            uiState = UiState.Success(
                listOf(
                    AiModelInfo(
                        aiSource = AiSource.Ollama,
                        name = "llama3.1",
                        model = "llama3.1",
                        size = 100,
                        digest = "ddd",
                        modifiedAt = "",
                        isSelected = true
                    ),
                    AiModelInfo(
                        aiSource = AiSource.Ollama,
                        name = "qwen2.5",
                        model = "qwen2.5",
                        size = 1000,
                        digest = "aaa",
                        modifiedAt = "",
                        isSelected = false
                    )
                )
            ),
            selectedAiSource = AiSource.Ollama
        ),
        onBack = {},
        onBackClicked = {},
        onRequestOllamaModels = {},
        onModelUpdateClick = {},
        onSourceSelected = {}
    )
}

@Composable
@Preview
fun ModelListScreenPreview() {
    val listState = rememberLazyListState()

    ModelListScreen(
        itemsModels = listOf(
            AiModelInfo(
                aiSource = AiSource.CloudRu,
                name = "ddfsfs",
                model = "m1",
                size = 100,
                digest = "ddd",
                modifiedAt = "",
                isSelected = false
            ),
            AiModelInfo(
                aiSource = AiSource.CloudRu,
                name = "ddfsfs1",
                model = "m2",
                size = 1000,
                digest = "aaa",
                modifiedAt = "",
                isSelected = true

            )
        ),
        listState = listState,
        onModelClick = { _ ->

        }
    )
}
