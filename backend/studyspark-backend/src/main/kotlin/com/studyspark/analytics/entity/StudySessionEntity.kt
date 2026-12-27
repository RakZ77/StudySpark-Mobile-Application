package com.studyspark.analytics.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "study_sessions")
class StudySessionEntity (
    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: UUID,

    @Column(name = "material_id", updatable = false)
    var materialId: UUID?,

    @Column(name = "started_at", nullable = false, updatable = false)
    var startedAt: OffsetDateTime,
    ){

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "ended_at")
    var endedAt: OffsetDateTime? = null

    @Column(name = "duration_seconds", nullable = false)
    var durationSeconds: Int = 0

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime? = null
}