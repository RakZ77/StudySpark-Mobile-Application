package com.studyspark.analytics.repository

import com.studyspark.analytics.entity.StudySessionEntity
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.OffsetDateTime
import java.util.UUID

interface MaterialStudyTime {
    val materialId: UUID
    val totalSeconds: Long
    val sessionCount: Long
}

interface StudySessionRepository: JpaRepository<StudySessionEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): StudySessionEntity?

    fun findAllByUserIdAndEndedAtIsNull(userId: UUID): List<StudySessionEntity>

    fun findByUserIdOrderByStartedAtDesc(userId: UUID, pageable: Pageable): List<StudySessionEntity>

    fun findByUserIdAndMaterialIdOrderByStartedAtDesc(
        userId: UUID,
        materialId: UUID,
        pageable: Pageable
    ): List<StudySessionEntity>

    fun findByUserIdAndEndedAtIsNotNullAndStartedAtGreaterThanEqualOrderByStartedAtAsc(
        userId: UUID,
        from: OffsetDateTime
    ): List<StudySessionEntity>

    fun countByUserIdAndEndedAtIsNotNull(userId: UUID): Long

    @Query("select coalesce(sum(s.durationSeconds), 0L) from StudySessionEntity s where s.userId = :userId")
    fun sumDurationSeconds(@Param("userId") userId: UUID): Long

    @Query(
        "select s.materialId as materialId, sum(s.durationSeconds) as totalSeconds, count(s) as sessionCount " +
                "from StudySessionEntity s where s.userId = :userId and s.materialId is not null " +
                "group by s.materialId order by sum(s.durationSeconds) desc"
    )
    fun findStudyTimeByMaterial(@Param("userId") userId: UUID, pageable: Pageable): List<MaterialStudyTime>
}