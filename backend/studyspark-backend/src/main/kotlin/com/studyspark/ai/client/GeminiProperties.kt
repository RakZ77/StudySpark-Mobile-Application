package com.studyspark.ai.client

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.gemini")
data class GeminiProperties(
    val apiKey: String,
    val baseUrl: String,
    val model: String,
    val timeoutSeconds: Long,
    val fallbackModel: String? = null
)