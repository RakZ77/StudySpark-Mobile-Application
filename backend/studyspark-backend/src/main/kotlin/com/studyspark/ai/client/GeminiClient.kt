package com.studyspark.ai.client

import com.studyspark.common.exception.AiServiceException
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import java.util.Base64

private const val EXTRACTION_PROMPT =
    "Extract all the text from this document exactly as written. " +
            "Keep the original language and layout (headings, lists, tables). " +
            "Do not translate, summarize or add anything."

private const val MAX_ATTEMPTS = 3
private val RETRYABLE_STATUSES = setOf(429, 500, 502, 503, 504)

@Component
class GeminiClient(
    private val properties: GeminiProperties,
    private val jsonMapper: JsonMapper
) {

    private val log = LoggerFactory.getLogger(GeminiClient::class.java)

    private val restClient: RestClient = RestClient.builder()
        .baseUrl(properties.baseUrl)
        .requestFactory(
            SimpleClientHttpRequestFactory().apply {
                setConnectTimeout(Duration.ofSeconds(10))
                setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds))
            }
        )
        .build()

    /** Sends the file to Gemini and returns the text it read from it. */
    fun extractText(fileBytes: ByteArray, mimeType: String): String {
        val body = mapOf(
            "contents" to listOf(
                mapOf(
                    "parts" to listOf(
                        mapOf("text" to EXTRACTION_PROMPT),
                        mapOf(
                            "inline_data" to mapOf(
                                "mime_type" to mimeType,
                                "data" to Base64.getEncoder().encodeToString(fileBytes)
                            )
                        )
                    )
                )
            )
        )

        val rawResponse = sendWithRetry(body)

        val response = parseResponse(rawResponse.body, rawResponse.headers.contentType)

        val text = response?.candidates?.firstOrNull()?.content?.parts
            ?.filter { it.thought != true }
            ?.mapNotNull { it.text }
            ?.joinToString("")
            ?.trim()

        if (text.isNullOrEmpty()) {
            val candidate = response?.candidates?.firstOrNull()
            val reason = response?.promptFeedback?.blockReason ?: candidate?.finishReason
            val ratings = candidate?.safetyRatings?.joinToString {
                "${it.category}=${it.probability}" + if (it.blocked == true) " (blocked)" else ""
            }
            log.warn("Gemini returned no text. reason={}, safetyRatings={}", reason, ratings)

            throw AiServiceException(
                if (reason == "SAFETY") {
                    "The AI service declined to read this document because of its safety filters"
                } else {
                    "The AI service returned no text" + (reason?.let { " ($it)" } ?: "")
                }
            )
        }
        return text
    }

    private fun parseResponse(raw: String?, contentType: MediaType?): GeminiResponse {
        if (raw.isNullOrBlank()) {
            log.warn("Gemini returned an empty body (content type: {})", contentType)
            throw AiServiceException("The AI service returned an empty response")
        }

        return try {
            jsonMapper.readValue(raw, GeminiResponse::class.java)
        } catch (ex: Exception) {
            // Temporary diagnostic: remove the 'Start' part once this is understood, because it can contain document text.
            log.warn(
                "Could not parse Gemini response (content type: {}, {} chars). Start: {}",
                contentType, raw.length, raw.take(200)
            )
            throw AiServiceException("The AI service returned a response we could not read")
        }
    }

    private fun sendWithRetry(body: Map<String, Any>): ResponseEntity<String> {
        var attempt = 1
        while (true) {
            try {
                return restClient.post()
                    .uri("/models/{model}:generateContent", properties.model)
                    .header("x-goog-api-key", properties.apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toEntity(String::class.java)
            } catch (ex: RestClientResponseException) {
                val status = ex.statusCode.value()
                log.warn(
                    "Gemini request failed with HTTP {} (attempt {}/{}): {}",
                    status, attempt, MAX_ATTEMPTS, ex.responseBodyAsString.take(300)
                )
                if (status !in RETRYABLE_STATUSES || attempt == MAX_ATTEMPTS) {
                    throw AiServiceException("The AI service returned an error (HTTP $status)")
                }
            } catch (ex: ResourceAccessException) {
                log.warn("Could not reach Gemini (attempt {}/{}): {}", attempt, MAX_ATTEMPTS, ex.message)
                if (attempt == MAX_ATTEMPTS) {
                    throw AiServiceException("Could not reach the AI service")
                }
            }

            try {
                Thread.sleep(attempt * 2000L) // waits 2 s, then 4 s
            } catch (ex: InterruptedException) {
                Thread.currentThread().interrupt()
                throw AiServiceException("Extraction was interrupted")
            }
            attempt++
        }
    }
}