package com.studyspark.quiz.service

import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.quiz.dto.QuizDetailResponse
import com.studyspark.quiz.dto.QuizSummaryResponse
import com.studyspark.quiz.entity.QuizEntity
import com.studyspark.quiz.repository.QuizOptionRepository
import com.studyspark.quiz.repository.QuizQuestionRepository
import com.studyspark.quiz.repository.QuizRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class QuizService(
    private val quizRepository: QuizRepository,
    private val questionRepository: QuizQuestionRepository,
    private val optionRepository: QuizOptionRepository
) {

    @Transactional(readOnly = true)
    fun getQuizzes(userId: UUID, materialId: UUID?): List<QuizSummaryResponse> {
        val quizzes = if (materialId != null) {
            quizRepository.findAllByUserIdAndMaterialIdOrderByCreatedAtDesc(userId, materialId)
        } else {
            quizRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
        }
        if (quizzes.isEmpty()) return emptyList()

        val counts = questionRepository.countByQuizIds(quizzes.map { requireNotNull(it.id) })
            .associate { it.quizId to it.total }

        return quizzes.map {
            QuizSummaryResponse(
                id = requireNotNull(it.id),
                materialId = it.materialId,
                title = it.title,
                description = it.description,
                questionCount = counts[it.id] ?: 0L,
                createdAt = requireNotNull(it.createdAt)
            )
        }
    }

    @Transactional(readOnly = true)
    fun getQuiz(userId: UUID, quizId: UUID): QuizDetailResponse {
        val quiz = findOwnedQuiz(userId, quizId)
        val questions = questionRepository.findAllByQuizIdOrderByPositionAsc(quizId)
        val options = if (questions.isEmpty()) {
            emptyMap()
        } else {
            optionRepository.findAllByQuestionIdInOrderByPositionAsc(questions.map { requireNotNull(it.id) })
                .groupBy { it.questionId }
        }
        return quiz.toDetailResponse(questions, options)
    }

    @Transactional
    fun deleteQuiz(userId: UUID, quizId: UUID) {
        quizRepository.delete(findOwnedQuiz(userId, quizId))
    }

    private fun findOwnedQuiz(userId: UUID, quizId: UUID): QuizEntity =
        quizRepository.findByIdAndUserId(quizId, userId)
            ?: throw ResourceNotFoundException("Quiz not found")
}