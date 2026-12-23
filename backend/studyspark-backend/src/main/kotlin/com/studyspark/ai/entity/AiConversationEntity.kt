package com.studyspark.ai.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "ai_conversations")
class AiConversationEntity(

    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: UUID,

    @Column(name = "material_id")
    var materialId: UUID?,

    @Column(name = "title", nullable = false, length = 255)
    var title: String,

    // Set by hand on every new message, so the list can be sorted by latest activity.
    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime = OffsetDateTime.now()
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime? = null
}