package com.delminius.mdnotes.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BaseUrlProvider {
    val target: StateFlow<BackendTarget>
        field = MutableStateFlow(value = BackendTarget.KTOR)

    val baseUrl: String
        get() = target.value.baseUrl

    fun toggle() {
        target.value = when (target.value) {
            BackendTarget.KTOR -> BackendTarget.GO
            BackendTarget.GO -> BackendTarget.KTOR
        }
    }
}