package com.studyspark.quiz.repository

import com.studyspark.quiz.entity.QuizEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface QuizRepository : JpaRepository<QuizEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): QuizEntity?

    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<QuizEntity>

    fun findAllByUserIdAndMaterialIdOrderByCreatedAtDesc(userId: UUID, materialId: UUID): List<QuizEntity>
}