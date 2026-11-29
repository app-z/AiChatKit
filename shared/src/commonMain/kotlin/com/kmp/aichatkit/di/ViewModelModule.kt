package com.kmp.aichatkit.di

import com.kmp.aichatkit.chat.ChatViewModel
import com.kmp.aichatkit.home.HomeViewModel
import com.kmp.aichatkit.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ChatViewModel)
    viewModelOf(::HomeViewModel)
}
