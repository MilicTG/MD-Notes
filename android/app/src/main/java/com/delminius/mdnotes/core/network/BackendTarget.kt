package com.delminius.mdnotes.core.network

enum class BackendTarget(
    val label: String,
    val baseUrl: String
) {
    KTOR(label = "Ktor :8080", baseUrl = "http://10.0.2.2:8080"),
    GO(label = "Go :8081", baseUrl = "http://10.0.2.2:8081"),
}