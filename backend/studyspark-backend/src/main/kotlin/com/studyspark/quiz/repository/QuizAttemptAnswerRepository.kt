package com.studyspark.quiz.repository

import com.studyspark.quiz.entity.QuizAttemptAnswerEntity
import com.studyspark.quiz.entity.QuizAttemptEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface QuizAttemptAnswerRepository: JpaRepository<QuizAttemptAnswerEntity, UUID> {

    fun findAllByAttemptId(attemptId: UUID): List<QuizAttemptAnswerEntity>
}