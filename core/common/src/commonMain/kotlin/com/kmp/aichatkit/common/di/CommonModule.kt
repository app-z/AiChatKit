package com.kmp.aichatkit.common.di

import com.kmp.aichatkit.common.AppDispatchers
import com.kmp.aichatkit.common.DefaultAppDispatchers
import org.koin.dsl.module

var commonModule = module {

    single<AppDispatchers> { DefaultAppDispatchers() }
}
