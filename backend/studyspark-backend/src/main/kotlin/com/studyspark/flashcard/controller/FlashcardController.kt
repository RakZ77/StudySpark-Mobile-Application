package com.studyspark.flashcard.controller

import com.studyspark.common.userId
import com.studyspark.flashcard.dto.CardRequest
import com.studyspark.flashcard.dto.CardResponse
import com.studyspark.flashcard.dto.CreateDeckRequest
import com.studyspark.flashcard.dto.DeckResponse
import com.studyspark.flashcard.dto.GenerateFlashcardsRequest
import com.studyspark.flashcard.dto.GeneratedDeckResponse
import com.studyspark.flashcard.dto.UpdateDeckRequest
import com.studyspark.flashcard.repository.FlashcardRepository
import com.studyspark.flashcard.service.FlashcardGenerationService
import com.studyspark.flashcard.service.FlashcardService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.RequestEntity
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
class FlashcardController(
    private val flashcardService: FlashcardService,
    private val flashcardGenerationService: FlashcardGenerationService
    ) {

    @PostMapping("/api/decks")
    fun createDeck(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateDeckRequest
    ): ResponseEntity<DeckResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(flashcardService.createDeck(jwt.userId(), request))

    @GetMapping("/api/decks")
    fun getDecks(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) materialId: UUID?
    ): List<DeckResponse> =
        flashcardService.getDecks(jwt.userId(), materialId)

    @GetMapping("/api/decks/{id}")
    fun getDeck(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): DeckResponse =
        flashcardService.getDeck(jwt.userId(), id)

    @PutMapping("/api/decks/{id}")
    fun updateDeck(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateDeckRequest
    ): DeckResponse =
        flashcardService.updateDeck(jwt.userId(), id, request)

    @DeleteMapping("/api/decks/{id}")
    fun deleteDeck(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): ResponseEntity<Void> {
        flashcardService.deleteDeck(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/api/decks/{deckId}/cards")
    fun createCard(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable deckId: UUID,
        @Valid @RequestBody request: CardRequest
    ): ResponseEntity<CardResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(flashcardService.createCard(jwt.userId(), deckId, request))

    @GetMapping("/api/decks/{deckId}/cards")
    fun getCards(@AuthenticationPrincipal jwt: Jwt, @PathVariable deckId: UUID): List<CardResponse> =
        flashcardService.getCards(jwt.userId(), deckId)

    @PutMapping("/api/cards/{id}")
    fun updateCard(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: CardRequest
    ): CardResponse =
        flashcardService.updateCard(jwt.userId(), id, request)

    @DeleteMapping("/api/cards/{id}")
    fun deleteCard(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): ResponseEntity<Void> {
        flashcardService.deleteCard(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/api/materials/{materialId}/flashcards/generate")
    fun generateFlashcards(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable materialId: UUID,
        @Valid @RequestBody(required = false) request: GenerateFlashcardsRequest?
    ): ResponseEntity<GeneratedDeckResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            flashcardGenerationService.generate(jwt.userId(), materialId, request ?: GenerateFlashcardsRequest())
        )
}