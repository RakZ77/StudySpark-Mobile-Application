package com.studyspark.flashcard.dto

import java.time.OffsetDateTime
import java.util.UUID

data class CardResponse (
    val id: UUID,
    val deckId: UUID,
    val question: String,
    val answer: String,
    val position: Int,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime,
)