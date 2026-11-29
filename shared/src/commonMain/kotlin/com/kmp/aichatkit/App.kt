package com.kmp.aichatkit

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import com.kmp.aichatkit.common.di.commonModule
import com.kmp.aichatkit.network.di.networkModule
import com.kmp.aichatkit.storages.di.commonDatabaseModule
import com.kmp.aichatkit.storages.di.storageModule
import com.kmp.aichatkit.di.shouldRefactorModule
import com.kmp.aichatkit.di.viewModelModule
import com.kmp.aichatkit.domain.di.domainModule
import com.kmp.aichatkit.util.platformModule
import io.github.vinceglb.filekit.coil.addPlatformFileSupport
import org.koin.compose.KoinApplication
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.koinConfiguration

@Composable
@Preview
fun App(
    appDeclaration: KoinAppDeclaration = {}
) {

    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                addPlatformFileSupport()
            }
            .build()
    }

    KoinApplication(configuration = koinConfiguration {
        appDeclaration()
        modules(
            platformModule,
            viewModelModule,
            shouldRefactorModule,
            commonDatabaseModule,
            domainModule,
            networkModule,
            storageModule,
            commonModule
        )
    }) {
        MaterialTheme {
            RootScreen()
        }
    }
}