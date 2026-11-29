package com.kmp.aichatkit.storages.di

import com.kmp.aichatkit.domain.datasource.ChatRepository
import com.kmp.aichatkit.domain.datasource.ModelsRepository
import com.kmp.aichatkit.storages.datasource.ChatDataSourceDb
import com.kmp.aichatkit.storages.datasource.ModelsDataSourceDb
import com.kmp.aichatkit.Settings
import org.koin.dsl.module

val storageModule = module {

    single<ChatRepository> { ChatDataSourceDb(get()) }

    single<ModelsRepository> { ModelsDataSourceDb(get()) }

    single <Settings> { Settings() }
}
