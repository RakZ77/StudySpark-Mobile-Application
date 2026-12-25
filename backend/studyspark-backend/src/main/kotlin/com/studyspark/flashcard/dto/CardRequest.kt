package com.studyspark.flashcard.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CardRequest (
    @field:NotBlank(message = "Question is required")
    @field:Size(max = 2000, message = "Question must be at most 2000 characters")
    val question: String,

    @field:NotBlank(message = "Answer is required")
    @field:Size(max = 4000, message = "Answer must be at most 4000 characters")
    val answer: String
)