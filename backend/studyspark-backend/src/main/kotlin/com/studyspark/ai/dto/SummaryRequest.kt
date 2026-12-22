package com.studyspark.ai.dto

import jakarta.validation.constraints.Pattern

data class SummaryRequest(

    @field:Pattern(
        regexp = "standard|detailed|bullet_points",
        message = "Type must be standard, detailed or bullet_points"
    )
    val type: String? = null,

    @field:Pattern(regexp = "en|km", message = "Language must be en or km")
    val language: String? = null,

    val regenerate: Boolean = false
)