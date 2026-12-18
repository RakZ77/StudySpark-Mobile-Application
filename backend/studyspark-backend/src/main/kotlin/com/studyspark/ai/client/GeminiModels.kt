package com.studyspark.ai.client

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null,
    val promptFeedback: GeminiPromptFeedback? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class GeminiContent(
    val parts: List<GeminiPart>? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class GeminiPart(
    val text: String? = null,
    val thought: Boolean? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class GeminiPromptFeedback(
    val blockReason: String? = null
)