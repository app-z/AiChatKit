package com.kmp.ollamechat.storages.di

import com.kmp.ollamechat.domain.datasource.ChatRepository
import com.kmp.ollamechat.domain.datasource.ModelsRepository
import com.kmp.ollamechat.storages.datasource.ChatDataSourceDb
import com.kmp.ollamechat.storages.datasource.ModelsDataSourceDb
import com.kmp.ollamechat.storages.settings.Settings
import org.koin.dsl.module

val storageModule = module {

    single<ChatRepository> { ChatDataSourceDb(get()) }

    single<ModelsRepository> { ModelsDataSourceDb(get()) }

    single <Settings> { Settings() }
}
