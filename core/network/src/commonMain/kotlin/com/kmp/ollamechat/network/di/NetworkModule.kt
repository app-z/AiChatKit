package com.kmp.ollamechat.network.di

import com.kmp.ollamechat.domain.datasource.CloudRuRepository
import com.kmp.ollamechat.domain.datasource.OllamaRepository
import com.kmp.ollamechat.network.client.CloudRuModelClient
import com.kmp.ollamechat.network.client.CloudRuStreamApiClient
import com.kmp.ollamechat.network.client.OllamaModelClient
import com.kmp.ollamechat.network.client.ServersConfig
import com.kmp.ollamechat.network.client.StreamOllamaClient
import com.kmp.ollamechat.network.datasource.CloudRuDataSource
import com.kmp.ollamechat.network.datasource.OllamaDataSource
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single<ServersConfig> { ServersConfig() }

    single<HttpClient> {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                }
                )
            }

            install(HttpTimeout) {
                requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
                socketTimeoutMillis = 120_000
                connectTimeoutMillis = 15_000
            }

        }
    }

    single {
        Json { ignoreUnknownKeys = true; isLenient = true }
    }

    single<ServersConfig> { ServersConfig() }

    single<OllamaRepository> {
        OllamaDataSource(
            get(),
            get(),
            get(),
            get()
        )
    }

    single<StreamOllamaClient> { StreamOllamaClient(get(), get()) }

    single<OllamaModelClient> { OllamaModelClient(get()) }

    single<CloudRuStreamApiClient> { CloudRuStreamApiClient(get(), get()) }

    single<CloudRuRepository> {
        CloudRuDataSource(
            get(),
            get(),
            get(),
            get()
        )
    }

    single<CloudRuDataSource> {
        CloudRuDataSource(
            get(),
            get(),
            get(),
            get()
        )
    }

    single<CloudRuModelClient> { CloudRuModelClient(get()) }
}
