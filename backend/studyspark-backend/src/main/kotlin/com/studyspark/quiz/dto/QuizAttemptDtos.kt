package com.studyspark.quiz.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.OffsetDateTime
import java.util.UUID

data class AnswerRequest(

    @field:NotNull(message = "questionId is required")
    val questionId: UUID? = null,

    @field:NotNull(message = "selectedOptionId is required")
    val selectedOptionId: UUID? = null
)

data class SubmitAttemptRequest(

    @field:Valid
    @field:Size(max = 100, message = "Too many answers")
    val answers: List<AnswerRequest> = emptyList()
)

data class AttemptResponse(
    val id: UUID,
    val quizId: UUID,
    val startedAt: OffsetDateTime,
    val completedAt: OffsetDateTime?,
    val score: Double?,
    val totalPoints: Int,
    val percent: Int?
)

data class ResultOptionResponse(
    val id: UUID,
    val text: String,
    val position: Int,
    val correct: Boolean
)

data class AnswerResultResponse(
    val questionId: UUID,
    val questionText: String,
    val points: Int,
    val position: Int,
    val selectedOptionId: UUID?,
    val correctOptionId: UUID?,
    val correct: Boolean,
    val options: List<ResultOptionResponse>
)

data class AttemptResultResponse(
    val attempt: AttemptResponse,
    val answers: List<AnswerResultResponse>
)