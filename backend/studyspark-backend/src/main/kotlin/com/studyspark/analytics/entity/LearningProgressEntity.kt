package com.studyspark.analytics.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "learning_progress")
class LearningProgressEntity (
    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: UUID,

    @Column(name = "material_id", nullable = false, updatable = false)
    var materialId: UUID
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "mastery_level", nullable = false, precision = 5, scale = 2)
    var masteryLevel: BigDecimal = BigDecimal.ZERO

    @Column(name = "total_reviews", nullable = false)
    var totalReviews: Int = 0

    @Column(name = "correct_reviews", nullable = false)
    var correctReviews: Int = 0

    @Column(name = "last_studied_at")
    var lastStudiedAt: OffsetDateTime? = null

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    var createdAt: OffsetDateTime? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime? = null

}