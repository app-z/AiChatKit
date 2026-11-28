package com.kmp.ollamechat.domain.di

import com.kmp.ollamechat.domain.model.AiSource
import com.kmp.ollamechat.domain.strategy.ChatStrategy
import com.kmp.ollamechat.domain.strategy.CloudRuChatStrategy
import com.kmp.ollamechat.domain.usecase.LocalDbUseCase
import com.kmp.ollamechat.domain.strategy.OllamaChatStrategy
import com.kmp.ollamechat.domain.usecase.OllamaModelsUseCase
import com.kmp.ollamechat.domain.usecase.ChatStreamUseCase
import com.kmp.ollamechat.domain.usecase.SettingsUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.module

val domainModule = module {

    factory<ChatStreamUseCase> { ChatStreamUseCase(get()) }

    factory<LocalDbUseCase> {
        LocalDbUseCase(
            get(),
            get(),
            get()
        )
    }

    factory<OllamaModelsUseCase> {
        OllamaModelsUseCase(get(), get())
    }


    // Strategies

    single<ChatStrategy>(named(AiSource.Ollama)) {
        OllamaChatStrategy(get())
    }
    single<ChatStrategy>(named(AiSource.CloudRu)) {
        CloudRuChatStrategy(get())
    }

    single<ChatStreamUseCase> {
        ChatStreamUseCase(
            strategies = mapOf(
                AiSource.Ollama to get<ChatStrategy>(named(AiSource.Ollama)),
                AiSource.CloudRu to get<ChatStrategy>(named(AiSource.CloudRu))
            )
        )
    }

    single<SettingsUseCase> { SettingsUseCase() }
}
