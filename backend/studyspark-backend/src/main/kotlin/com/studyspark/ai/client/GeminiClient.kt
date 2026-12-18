package com.studyspark.ai.client

import com.studyspark.common.exception.AiServiceException
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException
import java.time.Duration
import java.util.Base64

private const val EXTRACTION_PROMPT =
    "Extract all the text from this document exactly as written. " +
            "Keep the original language and layout (headings, lists, tables). " +
            "Do not translate, summarize or add anything."

@Component
class GeminiClient(
    private val properties: GeminiProperties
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

        val response = try {
            restClient.post()
                .uri("/models/{model}:generateContent", properties.model)
                .header("x-goog-api-key", properties.apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(GeminiResponse::class.java)
        } catch (ex: RestClientResponseException) {
            log.warn("Gemini request failed with HTTP {}", ex.statusCode.value())
            throw AiServiceException("The AI service returned an error (HTTP ${ex.statusCode.value()})")
        } catch (ex: ResourceAccessException) {
            log.warn("Could not reach Gemini: {}", ex.message)
            throw AiServiceException("Could not reach the AI service")
        }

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
}