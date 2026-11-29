package com.kmp.aichatkit.home

import com.kmp.aichatkit.generated.resources.Res
import com.kmp.aichatkit.generated.resources.home
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource


@Composable
fun HomeScreen(
    onChatRoute: () -> Unit,
    onSettings:() -> Unit,
    viewModel: HomeViewModel
) {

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(stringResource(Res.string.home))
            })
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Button(onClick = onChatRoute) {
                Text(text = "Chat Route")
            }

            Button(onClick = onSettings) {
                Text(text = "Settings")
            }

        }

    }


}