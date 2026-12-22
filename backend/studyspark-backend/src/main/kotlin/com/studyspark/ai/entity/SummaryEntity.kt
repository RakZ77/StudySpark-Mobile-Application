package com.studyspark.ai.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "summaries")
class SummaryEntity(

    @Column(name = "material_id", nullable = false, updatable = false)
    var materialId: UUID,

    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: UUID,

    @Column(name = "summary_content", nullable = false, columnDefinition = "text")
    var summaryContent: String,

    @Column(name = "summary_type", nullable = false, length = 30)
    var summaryType: String,

    @Column(name = "language", nullable = false, length = 10)
    var language: String
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime? = null
}