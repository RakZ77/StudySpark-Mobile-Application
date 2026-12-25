package com.studyspark.flashcard.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "flashcards")
class FlashcardEntity (

    @Column(name = "deck_id", nullable = false, updatable = false)
    var deckId: UUID,

    @Column(name = "question", nullable = false, columnDefinition = "text")
    var question: String,

    @Column(name = "answer", nullable = false, columnDefinition = "text")
    var answer: String,

    // "position" is also an SQL function name, so the column name is quoted to be safe.
    @Column(name = "\"position\"", nullable = false)
    var position: Int
    ) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt : OffsetDateTime? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime? = null
}