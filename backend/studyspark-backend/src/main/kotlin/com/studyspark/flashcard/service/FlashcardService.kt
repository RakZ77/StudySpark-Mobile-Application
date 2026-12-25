package com.studyspark.flashcard.service

import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.flashcard.dto.CardRequest
import com.studyspark.flashcard.dto.CardResponse
import com.studyspark.flashcard.dto.CreateDeckRequest
import com.studyspark.flashcard.dto.DeckResponse
import com.studyspark.flashcard.dto.UpdateDeckRequest
import com.studyspark.flashcard.entity.FlashcardDeckEntity
import com.studyspark.flashcard.entity.FlashcardEntity
import com.studyspark.flashcard.repository.FlashcardDeckRepository
import com.studyspark.flashcard.repository.FlashcardRepository
import com.studyspark.material.repository.StudyMaterialRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class FlashcardService(
    private val deckRepository: FlashcardDeckRepository,
    private val cardRepository: FlashcardRepository,
    private val materialRepository: StudyMaterialRepository
) {

    // ---- Decks ----

    @Transactional
    fun createDeck(userId: UUID, request: CreateDeckRequest): DeckResponse {
        request.materialId?.let {
            materialRepository.findByIdAndUserId(it, userId)
                ?: throw ResourceNotFoundException("Material not found")
        }

        val deck = deckRepository.saveAndFlush(
            FlashcardDeckEntity(
                userId = userId,
                materialId = request.materialId,
                title = request.title.trim(),
                description = cleanDescription(request.description)
            )
        )
        return deck.toResponse(0)
    }

    @Transactional(readOnly = true)
    fun getDecks(userId: UUID, materialId: UUID?): List<DeckResponse> {
        val decks = if (materialId != null) {
            deckRepository.findAllByUserIdAndMaterialIdOrderByUpdatedAtDesc(userId, materialId)
        } else {
            deckRepository.findAllByUserIdOrderByUpdatedAtDesc(userId)
        }
        if (decks.isEmpty()) return emptyList()

        val counts = cardRepository.countByDeckIds(decks.map { requireNotNull(it.id) })
            .associate { it.deckId to it.total }
        return decks.map { it.toResponse(counts[it.id] ?: 0L) }
    }

    @Transactional(readOnly = true)
    fun getDeck(userId: UUID, deckId: UUID): DeckResponse {
        val deck = findOwnedDeck(userId, deckId)
        return deck.toResponse(cardRepository.countByDeckId(deckId))
    }

    @Transactional
    fun updateDeck(userId: UUID, deckId: UUID, request: UpdateDeckRequest): DeckResponse {
        val deck = findOwnedDeck(userId, deckId)
        deck.title = request.title.trim()
        deck.description = cleanDescription(request.description)

        val saved = deckRepository.saveAndFlush(deck)
        return saved.toResponse(cardRepository.countByDeckId(deckId))
    }

    @Transactional
    fun deleteDeck(userId: UUID, deckId: UUID) {
        deckRepository.delete(findOwnedDeck(userId, deckId))
    }

    // ---- Cards ----

    @Transactional
    fun createCard(userId: UUID, deckId: UUID, request: CardRequest): CardResponse {
        findOwnedDeck(userId, deckId)

        val card = cardRepository.saveAndFlush(
            FlashcardEntity(
                deckId = deckId,
                question = request.question.trim(),
                answer = request.answer.trim(),
                position = cardRepository.findMaxPosition(deckId) + 1
            )
        )
        return card.toResponse()
    }

    @Transactional(readOnly = true)
    fun getCards(userId: UUID, deckId: UUID): List<CardResponse> {
        findOwnedDeck(userId, deckId)
        return cardRepository.findAllByDeckIdOrderByPositionAscCreatedAtAsc(deckId).map { it.toResponse() }
    }

    @Transactional
    fun updateCard(userId: UUID, cardId: UUID, request: CardRequest): CardResponse {
        val card = findOwnedCard(userId, cardId)
        card.question = request.question.trim()
        card.answer = request.answer.trim()
        return cardRepository.saveAndFlush(card).toResponse()
    }

    @Transactional
    fun deleteCard(userId: UUID, cardId: UUID) {
        cardRepository.delete(findOwnedCard(userId, cardId))
    }

    // ---- Helpers ----

    private fun findOwnedDeck(userId: UUID, deckId: UUID): FlashcardDeckEntity =
        deckRepository.findByIdAndUserId(deckId, userId)
            ?: throw ResourceNotFoundException("Deck not found")

    private fun findOwnedCard(userId: UUID, cardId: UUID): FlashcardEntity =
        cardRepository.findOwnedById(cardId, userId)
            ?: throw ResourceNotFoundException("Card not found")

    private fun cleanDescription(description: String?): String? =
        description?.trim()?.takeIf { it.isNotEmpty() }

    private fun FlashcardDeckEntity.toResponse(cardCount: Long) = DeckResponse(
        id = requireNotNull(id),
        materialId = materialId,
        title = title,
        description = description,
        cardCount = cardCount,
        createdAt = requireNotNull(createdAt),
        updatedAt = requireNotNull(updatedAt)
    )

    private fun FlashcardEntity.toResponse() = CardResponse(
        id = requireNotNull(id),
        deckId = deckId,
        question = question,
        answer = answer,
        position = position,
        createdAt = requireNotNull(createdAt),
        updatedAt = requireNotNull(updatedAt)
    )
}