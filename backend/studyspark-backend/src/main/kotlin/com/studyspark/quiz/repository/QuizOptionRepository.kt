package com.studyspark.quiz.repository

import com.studyspark.quiz.entity.QuizOptionEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface QuizOptionRepository : JpaRepository<QuizOptionEntity, UUID> {

    fun findAllByQuestionIdInOrderByPositionAsc(questionIds: Collection<UUID>): List<QuizOptionEntity>
}