package com.studyspark.flashcard.repository

import com.studyspark.flashcard.entity.FlashcardDeckEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FlashcardDeckRepository : JpaRepository<FlashcardDeckEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): FlashcardDeckEntity?

    fun findAllByUserIdOrderByUpdatedAtDesc(userId: UUID): List<FlashcardDeckEntity>

    fun findAllByUserIdAndMaterialIdOrderByUpdatedAtDesc(userId: UUID, materialId: UUID): List<FlashcardDeckEntity>

    fun countByUserId(userId: UUID): Long
}