package com.studyspark.ai.entity

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "ai_messages")
class AiMessageEntity(

    @Column(name = "conversation_id", nullable = false, updatable = false)
    var conversationId: UUID,

    @Column(name = "role", nullable = false, length = 20)
    var role: String,

    @Column(name = "content", nullable = false, columnDefinition = "text")
    var content: String,

    // Set explicitly (not auto-generated) so the question and answer always have distinct, correct times.
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
}