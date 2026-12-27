package com.studyspark.flashcard.repository

import com.studyspark.flashcard.entity.FlashcardEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface DeckCardCount {
    val deckId: UUID
    val total: Long
}

interface FlashcardRepository : JpaRepository<FlashcardEntity, UUID> {

    fun findAllByDeckIdOrderByPositionAscCreatedAtAsc(deckId: UUID): List<FlashcardEntity>

    fun countByDeckId(deckId: UUID): Long

    /** A card is "owned" when the deck it belongs to is owned by the user. */
    @Query(
        "select c from FlashcardEntity c where c.id = :id " +
                "and c.deckId in (select d.id from FlashcardDeckEntity d where d.userId = :userId)"
    )
    fun findOwnedById(@Param("id") id: UUID, @Param("userId") userId: UUID): FlashcardEntity?

    @Query("select coalesce(max(c.position), 0) from FlashcardEntity c where c.deckId = :deckId")
    fun findMaxPosition(@Param("deckId") deckId: UUID): Int

    @Query(
        "select c.deckId as deckId, count(c) as total from FlashcardEntity c " +
                "where c.deckId in :deckIds group by c.deckId"
    )
    fun countByDeckIds(@Param("deckIds") deckIds: Collection<UUID>): List<DeckCardCount>

    @Query(
        "select count(c) from FlashcardEntity c " +
                "where c.deckId in (select d.id from FlashcardDeckEntity d where d.userId = :userId)"
    )
    fun countByOwner(@Param("userId") userId: UUID): Long
}