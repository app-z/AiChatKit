package com.kmp.aichatkit.storages.di

import com.kmp.aichatkit.storages.database.AppDatabase
import com.kmp.aichatkit.storages.database.getRoomDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformDatabaseModule: Module

val commonDatabaseModule = module {
    includes(platformDatabaseModule)

    single<AppDatabase> {
        getRoomDatabase(builder = get())
    }

    single { get<AppDatabase>().MessagesDao() }

    single { get<AppDatabase>().ModelDao() }
}
