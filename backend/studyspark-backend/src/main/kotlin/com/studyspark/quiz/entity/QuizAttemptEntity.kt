package com.studyspark.quiz.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "quiz_attempts")
class QuizAttemptEntity(

    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: UUID,

    @Column(name = "quiz_id", nullable = false, updatable = false)
    var quizId: UUID,

    @Column(name = "total_points", nullable = false)
    var totalPoints: Int,

    @Column(name = "started_at", nullable = false, updatable = false)
    var startedAt: OffsetDateTime
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "score", precision = 8, scale = 2)
    var score: BigDecimal? = null

    @Column(name = "completed_at")
    var completedAt: OffsetDateTime? = null
}