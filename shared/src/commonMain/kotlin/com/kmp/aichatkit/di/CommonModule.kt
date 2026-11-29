package com.kmp.aichatkit.di

import com.kmp.aichatkit.chat.MessageUpdateStrategy
import com.kmp.aichatkit.util.ChatImageStorage
import org.koin.dsl.module

val shouldRefactorModule = module {


    factory { ChatImageStorage() }

    factory { MessageUpdateStrategy(get(), get()) }
}
