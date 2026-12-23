package com.studyspark.ai.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SendMessageRequest(

    @field:NotBlank(message = "Message is required")
    @field:Size(max = 4000, message = "Message must be at most 4000 characters")
    val content: String
)