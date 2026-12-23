package com.studyspark.ai.dto

import java.time.OffsetDateTime
import java.util.UUID

data class MessageResponse(
    val id: UUID,
    val role: String,
    val content: String,
    val createdAt: OffsetDateTime
)