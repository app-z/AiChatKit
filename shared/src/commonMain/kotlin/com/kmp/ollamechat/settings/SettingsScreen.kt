package com.kmp.ollamechat.settings

import aichatkit.shared.generated.resources.Res
import aichatkit.shared.generated.resources.models
import aichatkit.shared.generated.resources.settings
import aichatkit.shared.generated.resources.unknown_error
import aichatkit.shared.generated.resources.update_models
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmp.ollamechat.domain.model.AiModelInfo
import com.kmp.ollamechat.domain.model.AiSource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.MenuDefaults

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {

    val state by viewModel.ollamaModelsTagFlow.collectAsStateWithLifecycle()
    val selectedSource by viewModel.selectedAiSource.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    val snackbarHostState = remember { SnackbarHostState() }

    val unknownError = stringResource(Res.string.unknown_error)

    LaunchedEffect(state) {
        val errorState = state as? UiState.Error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = errorState.ex.message ?: unknownError,
            duration = SnackbarDuration.Long
        )

        if (state is UiState.Loading) {
            listState.scrollToItem(0)
        }
    }

    var isDropdownExpanded by remember { mutableStateOf(false) }
//    var selectedSource by remember { mutableStateOf(AiSource.Ollama) }

    val aiSources = listOf(AiSource.Ollama, AiSource.CloudRu)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        viewModel.requestOllamaModels(selectedSource)

                    }) {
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
                Box {
                    Button(onClick = { isDropdownExpanded = true }) {
                        Text(text = selectedSource.displayName, modifier = Modifier.padding(4.dp))
                    }

                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        aiSources.forEachIndexed { index, source ->
                            SelectableDropdownMenuItem(
                                selected = selectedSource == source,
                                onClick = {
                                    viewModel.setSelectedAiSource(source)
                                    isDropdownExpanded = false
                                    viewModel.requestOllamaModels(source)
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

                when (state) {
                    UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingIndicator()
                        }
                    }

                    is UiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = (state as UiState.Error).ex.message ?: unknownError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.padding(8.dp))
                            Button(onClick = { viewModel.requestOllamaModels(selectedSource) }) {
                                Text(stringResource(Res.string.update_models))
                            }
                        }
                    }

                    is UiState.Success -> {
                        ModelListScreen(
                            (state as UiState.Success).aiModelInfo,
                            listState,
                            onModelClick = { model ->
                                viewModel.onModelUpdateClick(model)
                            })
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

    Column {
        Text(
            modifier = Modifier.padding(start = 24.dp, top = 12.dp),
            text = stringResource(Res.string.models)
        )

        LazyColumn(
            modifier = Modifier.padding(12.dp),
            state = listState
        ) {
            items(
                items = itemsModels,
                key = { model -> model.name }
            ) { model ->
                // ??? habr.com/ru/companies/otus/articles/1049282/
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

        Spacer(Modifier.width(12.dp))

        Checkbox(
            checked = model.isSelected,
            onCheckedChange = null,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun ProgressIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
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
