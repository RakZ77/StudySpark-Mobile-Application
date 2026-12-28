package com.studyspark.quiz.entity

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "quiz_options")
class QuizOptionEntity(

    @Column(name = "question_id", nullable = false, updatable = false)
    var questionId: UUID,

    @Column(name = "option_text", nullable = false, columnDefinition = "text")
    var optionText: String,

    // Named "correct" (not "isCorrect") on purpose: Kotlin and JSON libraries disagree about "is"-prefixed names.
    @Column(name = "is_correct", nullable = false)
    var correct: Boolean,

    @Column(name = "\"position\"", nullable = false)
    var position: Int
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
}