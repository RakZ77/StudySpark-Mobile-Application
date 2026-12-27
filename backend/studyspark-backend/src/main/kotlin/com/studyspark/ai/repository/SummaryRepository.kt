package com.studyspark.ai.repository

import com.studyspark.ai.entity.SummaryEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SummaryRepository : JpaRepository<SummaryEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): SummaryEntity?

    fun findAllByMaterialIdAndUserIdOrderByCreatedAtDesc(materialId: UUID, userId: UUID): List<SummaryEntity>

    fun findFirstByMaterialIdAndUserIdAndSummaryTypeAndLanguageOrderByCreatedAtDesc(
        materialId: UUID,
        userId: UUID,
        summaryType: String,
        language: String
    ): SummaryEntity?

    fun countByUserId(userId: UUID): Long
}