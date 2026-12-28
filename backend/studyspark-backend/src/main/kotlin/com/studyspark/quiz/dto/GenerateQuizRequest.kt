package com.studyspark.quiz.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class GenerateQuizRequest(

    @field:Min(value = 1, message = "Question count must be at least 1")
    @field:Max(value = 20, message = "Question count cannot exceed 20")
    val questionCount: Int? = null,

    @field:Pattern(regexp = "en|km", message = "Language must be en or km")
    val language: String? = null,

    @field:Size(max = 255, message = "Title must be at most 255 characters")
    val title: String? = null
)