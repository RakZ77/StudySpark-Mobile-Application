package com.studyspark.ai.repository

import com.studyspark.ai.entity.AiConversationEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface AiConversationRepository : JpaRepository<AiConversationEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): AiConversationEntity?

    fun findAllByUserIdOrderByUpdatedAtDesc(userId: UUID): List<AiConversationEntity>

    fun findAllByUserIdAndMaterialIdOrderByUpdatedAtDesc(userId: UUID, materialId: UUID): List<AiConversationEntity>

    fun countByUserId(userId: UUID): Long
}