package com.studyspark.quiz.repository

import com.studyspark.quiz.entity.QuizQuestionEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface QuizQuestionCount {
    val quizId: UUID
    val total: Long
}

interface QuizQuestionRepository : JpaRepository<QuizQuestionEntity, UUID> {

    fun findAllByQuizIdOrderByPositionAsc(quizId: UUID): List<QuizQuestionEntity>

    @Query(
        "select q.quizId as quizId, count(q) as total from QuizQuestionEntity q " +
                "where q.quizId in :quizIds group by q.quizId"
    )
    fun countByQuizIds(@Param("quizIds") quizIds: Collection<UUID>): List<QuizQuestionCount>

    @Query("select coalesce(sum(q.points), 0L) from QuizQuestionEntity q where q.quizId = :quizId")
    fun sumPoints(@Param("quizId") quizId: UUID): Long
}