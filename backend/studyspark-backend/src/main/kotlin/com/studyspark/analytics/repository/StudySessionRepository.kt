package com.studyspark.analytics.repository

import com.studyspark.analytics.entity.StudySessionEntity
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StudySessionRepository: JpaRepository<StudySessionEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): StudySessionEntity?

    fun findAllByUserIdAndEndedAtIsNull(userId: UUID): List<StudySessionEntity>

    fun findByUserIdOrderByStartedAtDesc(userId: UUID, pageable: Pageable): List<StudySessionEntity>

    fun findByUserIdAndMaterialIdOrderByStartedAtDesc(
        userId: UUID,
        materialId: UUID,
        pageable: Pageable
    ): List<StudySessionEntity>
}