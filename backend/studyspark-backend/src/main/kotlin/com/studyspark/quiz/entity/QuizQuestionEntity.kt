package com.studyspark.quiz.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "quiz_questions")
class QuizQuestionEntity(

    @Column(name = "quiz_id", nullable = false, updatable = false)
    var quizId: UUID,

    @Column(name = "question_text", nullable = false, columnDefinition = "text")
    var questionText: String,

    @Column(name = "question_type", nullable = false, length = 30)
    var questionType: String = "multiple_choice",

    @Column(name = "points", nullable = false)
    var points: Int = 1,

    // "position" is also an SQL function name, so the column name is quoted to be safe.
    @Column(name = "\"position\"", nullable = false)
    var position: Int
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime? = null
}