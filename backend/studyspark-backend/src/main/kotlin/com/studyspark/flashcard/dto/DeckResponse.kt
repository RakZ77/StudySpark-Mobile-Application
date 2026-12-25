package com.studyspark.flashcard.dto

import java.time.OffsetDateTime
import java.util.UUID

data class DeckResponse (
    val id: UUID,
    val materialId: UUID?,
    val title: String,
    val description: String?,
    val cardCount: Long,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime,
    )