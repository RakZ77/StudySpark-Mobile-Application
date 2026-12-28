package com.studyspark.quiz.dto

import java.time.OffsetDateTime
import java.util.UUID

data class QuizSummaryResponse(
    val id: UUID,
    val materialId: UUID?,
    val title: String,
    val description: String?,
    val questionCount: Long,
    val createdAt: OffsetDateTime
)

/** A quiz as shown to the student BEFORE answering: options carry no "correct" flag. */
data class QuizOptionResponse(
    val id: UUID,
    val text: String,
    val position: Int
)

data class QuizQuestionResponse(
    val id: UUID,
    val text: String,
    val points: Int,
    val position: Int,
    val options: List<QuizOptionResponse>
)

data class QuizDetailResponse(
    val id: UUID,
    val materialId: UUID?,
    val title: String,
    val description: String?,
    val createdAt: OffsetDateTime,
    val questions: List<QuizQuestionResponse>
)