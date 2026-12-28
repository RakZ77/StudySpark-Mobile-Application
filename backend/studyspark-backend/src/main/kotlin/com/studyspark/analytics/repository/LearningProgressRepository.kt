package com.studyspark.analytics.repository

import com.studyspark.analytics.entity.LearningProgressEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface LearningProgressRepository: JpaRepository<LearningProgressEntity, UUID> {

    fun findByUserIdAndMaterialId(userId: UUID, materialId: UUID): LearningProgressEntity?

    fun findAllByUserIdOrderByLastStudiedAtDesc(userId: UUID): List<LearningProgressEntity>
}