package com.studyspark.flashcard.dto

import jakarta.validation.constraints.*


data class GenerateFlashcardsRequest(

    @field:Min(value = 1, message = "Count must be at least 1")
    @field:Max(value = 30, message = "Count cannot exceed 30")
    val count: Int? = null,

    @field:Pattern(regexp = "en|km", message = "Language must be en or km")
    val language: String? = null,

    @field:Size(max = 255, message = "Title must be at most 255 characters")
    val title: String? = null,
)