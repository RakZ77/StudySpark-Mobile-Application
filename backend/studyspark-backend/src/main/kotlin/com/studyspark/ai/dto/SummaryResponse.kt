package com.studyspark.ai.dto

import java.time.OffsetDateTime
import java.util.UUID

data class SummaryResponse(
    val id: UUID,
    val materialId: UUID,
    val summaryType: String,
    val language: String,
    val content: String,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
)