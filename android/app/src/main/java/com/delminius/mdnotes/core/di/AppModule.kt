package com.delminius.mdnotes.core.di

import com.delminius.mdnotes.core.network.BaseUrlProvider
import com.delminius.mdnotes.core.network.HttpClientFactory
import org.koin.dsl.module

val appModule = module {
    single { BaseUrlProvider() }
    single { HttpClientFactory.create() }
}