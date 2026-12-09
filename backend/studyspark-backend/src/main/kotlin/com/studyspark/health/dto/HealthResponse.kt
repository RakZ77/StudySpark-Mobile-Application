package com.studyspark.health.dto

data class HealthResponse(
    val status: String,
    val application: String,
    val database: String
    )
