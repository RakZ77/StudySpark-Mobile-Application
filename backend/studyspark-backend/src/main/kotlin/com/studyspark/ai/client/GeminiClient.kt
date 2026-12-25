package com.studyspark.ai.client

import com.studyspark.common.exception.AiServiceException
import org.slf4j.LoggerFactory
import org.springframework.core.NestedExceptionUtils
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestClientResponseException
import tools.jackson.databind.json.JsonMapper
import java.net.SocketTimeoutException
import java.time.Duration
import java.util.Base64

private const val EXTRACTION_PROMPT =
    "Extract all the text from this document exactly as written. " +
            "Keep the original language and layout (headings, lists, tables). " +
            "Do not translate, summarize or add anything."

private const val MAX_ATTEMPTS = 3
private val RETRYABLE_STATUSES = setOf(429, 500, 502, 503, 504)

data class ChatTurn(
    val role: String, // "user" or "model"
    val text: String
)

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

    /** Sends a file (PDF or image) to Gemini and returns the text it read from it. */
    fun extractText(fileBytes: ByteArray, mimeType: String): String =
        requestText(
            mapOf(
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
        )

    /** Asks Gemini to answer a text prompt, following the rules in [systemInstruction]. */
    fun generateText(systemInstruction: String, prompt: String): String =
        requestText(
            mapOf(
                "system_instruction" to mapOf(
                    "parts" to listOf(mapOf("text" to systemInstruction))
                ),
                "contents" to listOf(
                    mapOf(
                        "role" to "user",
                        "parts" to listOf(mapOf("text" to prompt))
                    )
                )
            )
        )

    /** Continues a conversation: [turns] must alternate user/model and end with a user turn. */
    fun chat(systemInstruction: String, turns: List<ChatTurn>): String =
        requestText(
            mapOf(
                "system_instruction" to mapOf(
                    "parts" to listOf(mapOf("text" to systemInstruction)),
                ),
                "contents" to turns.map { turn ->
                    mapOf(
                        "role" to turn.role,
                        "parts" to listOf(mapOf("text" to turn.text))
                    )
                }
            )
        )

    private fun requestText(body: Map<String, Any>): String {
        val primary = properties.model
        val fallback = properties.fallbackModel?.takeIf { it.isNotBlank() && it != primary }

        return try {
            requestTextWith(primary, body)
        } catch (ex: AiServiceException) {
            if (!ex.retryable || fallback == null) throw ex
            log.warn("Model {} is unavailable, trying fallback model {}", primary, fallback)
            requestTextWith(fallback, body)
        }
    }

    private fun requestTextWith(model: String, body: Map<String, Any>): String {
        val rawResponse = sendWithRetry(model, body)
        val response = parseResponse(rawResponse.body, rawResponse.headers.contentType)

        val text = response.candidates?.firstOrNull()?.content?.parts
            ?.filter { it.thought != true }
            ?.mapNotNull { it.text }
            ?.joinToString("")
            ?.trim()

        if (text.isNullOrEmpty()) {
            val candidate = response.candidates?.firstOrNull()
            val reason = response.promptFeedback?.blockReason ?: candidate?.finishReason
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

        log.info("Gemini answered using model {}", model)
        return text
    }

    private fun sendWithRetry(model: String, body: Map<String, Any>): ResponseEntity<String> {
        var attempt = 1
        while (true) {
            try {
                return restClient.post()
                    .uri("/models/{model}:generateContent", model)
                    .header("x-goog-api-key", properties.apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toEntity(String::class.java)
            } catch (ex: RestClientResponseException) {
                val status = ex.statusCode.value()
                val retryable = status in RETRYABLE_STATUSES
                log.warn(
                    "Gemini request to {} failed with HTTP {} (attempt {}/{}): {}",
                    model, status, attempt, MAX_ATTEMPTS, ex.responseBodyAsString.take(300)
                )
                if (!retryable || attempt == MAX_ATTEMPTS) {
                    throw AiServiceException("The AI service returned an error (HTTP $status)", retryable)
                }
            } catch (ex: RestClientException) {
                // Connection problems, timeouts, and failures while reading the reply all end up here.
                val cause = NestedExceptionUtils.getMostSpecificCause(ex)
                log.warn(
                    "Gemini request to {} failed (attempt {}/{}): {} [{}: {}]",
                    model, attempt, MAX_ATTEMPTS, ex.message, cause.javaClass.simpleName, cause.message
                )

                // A timeout has already cost a long wait, so don't repeat it on the same model.
                if (cause is SocketTimeoutException || attempt == MAX_ATTEMPTS) {
                    throw AiServiceException("The AI service did not respond in time", retryable = true)
                }
            }

            try {
                Thread.sleep(attempt * 2000L)
            } catch (ex: InterruptedException) {
                Thread.currentThread().interrupt()
                throw AiServiceException("The request was interrupted")
            }
            attempt++
        }
    }

    private fun parseResponse(raw: String?, contentType: MediaType?): GeminiResponse {
        if (raw.isNullOrBlank()) {
            log.warn("Gemini returned an empty body (content type: {})", contentType)
            throw AiServiceException("The AI service returned an empty response")
        }

        return try {
            jsonMapper.readValue(raw, GeminiResponse::class.java)
        } catch (ex: Exception) {
            log.warn("Could not parse Gemini response (content type: {}, {} chars)", contentType, raw.length)
            throw AiServiceException("The AI service returned a response we could not read")
        }
    }
}