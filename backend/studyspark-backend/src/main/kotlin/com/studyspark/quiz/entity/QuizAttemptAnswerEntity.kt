package com.studyspark.quiz.entity

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "quiz_attempt_answers")
class QuizAttemptAnswerEntity(

    @Column(name = "attempt_id", nullable = false, updatable = false)
    var attemptId: UUID,

    @Column(name = "question_id", nullable = false, updatable = false)
    var questionId: UUID,

    @Column(name = "selected_option_id")
    var selectedOptionId: UUID?,

    // Named "correct" (not "isCorrect") on purpose, as in QuizOptionEntity.
    @Column(name = "is_correct")
    var correct: Boolean?,

    @Column(name = "answered_at", nullable = false)
    var answeredAt: OffsetDateTime
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
}