package com.studyspark.flashcard.dto

data class GeneratedDeckResponse (
    val deck: DeckResponse,
    val cards: List<CardResponse>
)