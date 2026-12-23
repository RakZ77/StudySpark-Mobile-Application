package com.studyspark.ai.dto

import java.time.OffsetDateTime
import java.util.UUID

data class ConversationResponse(
    val id: UUID,
    val materialId: UUID?,
    val title: String,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
)