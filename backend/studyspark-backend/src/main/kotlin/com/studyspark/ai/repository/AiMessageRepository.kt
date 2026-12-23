package com.studyspark.ai.repository

import com.studyspark.ai.entity.AiMessageEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface AiMessageRepository : JpaRepository<AiMessageEntity, UUID> {

    fun findAllByConversationIdOrderByCreatedAtAsc(conversationId: UUID): List<AiMessageEntity>

    fun findTop20ByConversationIdOrderByCreatedAtDesc(conversationId: UUID): List<AiMessageEntity>
}