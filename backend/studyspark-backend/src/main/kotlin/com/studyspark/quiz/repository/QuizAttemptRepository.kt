package com.studyspark.quiz.repository

import com.studyspark.quiz.entity.QuizAttemptEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface QuizAttemptRepository: JpaRepository<QuizAttemptEntity, UUID> {
    fun findByIdAndUserId(id: UUID, userId: UUID): QuizAttemptEntity?

    fun findAllByQuizIdAndUserIdOrderByStartedAtDesc(quizId: UUID, userId: UUID): List<QuizAttemptEntity>
}