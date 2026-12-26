package com.studyspark.flashcard.service

import com.studyspark.flashcard.dto.CardResponse
import com.studyspark.flashcard.dto.DeckResponse
import com.studyspark.flashcard.entity.FlashcardDeckEntity
import com.studyspark.flashcard.entity.FlashcardEntity

fun FlashcardDeckEntity.toResponse(cardCount: Long) = DeckResponse(
    id = requireNotNull(id),
    materialId = materialId,
    title = title,
    description = description,
    cardCount = cardCount,
    createdAt = requireNotNull(createdAt),
    updatedAt = requireNotNull(updatedAt)
)

fun FlashcardEntity.toResponse() = CardResponse(
    id = requireNotNull(id),
    deckId = deckId,
    question = question,
    answer = answer,
    position = position,
    createdAt = requireNotNull(createdAt),
    updatedAt = requireNotNull(updatedAt)
)