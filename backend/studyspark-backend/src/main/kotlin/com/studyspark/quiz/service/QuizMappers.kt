package com.studyspark.quiz.service

import com.studyspark.quiz.dto.QuizDetailResponse
import com.studyspark.quiz.dto.QuizOptionResponse
import com.studyspark.quiz.dto.QuizQuestionResponse
import com.studyspark.quiz.entity.QuizEntity
import com.studyspark.quiz.entity.QuizOptionEntity
import com.studyspark.quiz.entity.QuizQuestionEntity
import java.util.UUID

fun QuizEntity.toDetailResponse(
    questions: List<QuizQuestionEntity>,
    optionsByQuestion: Map<UUID, List<QuizOptionEntity>>
) = QuizDetailResponse(
    id = requireNotNull(id),
    materialId = materialId,
    title = title,
    description = description,
    createdAt = requireNotNull(createdAt),
    questions = questions.map { question ->
        QuizQuestionResponse(
            id = requireNotNull(question.id),
            text = question.questionText,
            points = question.points,
            position = question.position,
            options = (optionsByQuestion[question.id] ?: emptyList()).map { option ->
                QuizOptionResponse(requireNotNull(option.id), option.optionText, option.position)
            }
        )
    }
)