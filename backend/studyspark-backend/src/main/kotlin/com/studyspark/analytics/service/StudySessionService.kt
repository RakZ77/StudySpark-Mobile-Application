package com.studyspark.analytics.service

import com.studyspark.analytics.dto.SessionResponse
import com.studyspark.analytics.dto.StartSessionRequest
import com.studyspark.analytics.entity.StudySessionEntity
import com.studyspark.analytics.repository.StudySessionRepository
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.material.repository.StudyMaterialRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.OffsetDateTime
import java.util.UUID

/** A single session never counts for more than this, so a forgotten session cannot inflate statistics. */
private const val MAX_SESSION_SECONDS = 2L * 60 * 60

@Service
class StudySessionService(
    private val sessionRepository: StudySessionRepository,
    private val materialRepository: StudyMaterialRepository
) {

    @Transactional
    fun startSession(userId: UUID, request: StartSessionRequest): SessionResponse {
        request.materialId?.let {
            materialRepository.findByIdAndUserId(it, userId)
                ?: throw ResourceNotFoundException("Material not found")
        }

        val now = OffsetDateTime.now()

        // Only one open session at a time: close any that were left open.
        sessionRepository.findAllByUserIdAndEndedAtIsNull(userId).forEach { close(it, now) }

        val session = sessionRepository.saveAndFlush(
            StudySessionEntity(userId = userId, materialId = request.materialId, startedAt = now)
        )
        return session.toResponse()
    }

    @Transactional
    fun endSession(userId: UUID, sessionId: UUID): SessionResponse {
        val session = sessionRepository.findByIdAndUserId(sessionId, userId)
            ?: throw ResourceNotFoundException("Study session not found")

        // Ending a session that is already closed is harmless: it just returns the stored result.
        if (session.endedAt == null) {
            close(session, OffsetDateTime.now())
            sessionRepository.saveAndFlush(session)
        }
        return session.toResponse()
    }

    @Transactional(readOnly = true)
    fun getSessions(userId: UUID, materialId: UUID?, limit: Int): List<SessionResponse> {
        val page = PageRequest.of(0, limit.coerceIn(1, 200))
        val sessions = if (materialId != null) {
            sessionRepository.findByUserIdAndMaterialIdOrderByStartedAtDesc(userId, materialId, page)
        } else {
            sessionRepository.findByUserIdOrderByStartedAtDesc(userId, page)
        }
        return sessions.map { it.toResponse() }
    }

    private fun close(session: StudySessionEntity, now: OffsetDateTime) {
        val elapsed = Duration.between(session.startedAt, now).seconds.coerceAtLeast(0)

        if (elapsed > MAX_SESSION_SECONDS) {
            session.durationSeconds = MAX_SESSION_SECONDS.toInt()
            session.endedAt = session.startedAt.plusSeconds(MAX_SESSION_SECONDS)
        } else {
            session.durationSeconds = elapsed.toInt()
            session.endedAt = now
        }
    }

    private fun StudySessionEntity.toResponse() = SessionResponse(
        id = requireNotNull(id),
        materialId = materialId,
        startedAt = startedAt,
        endedAt = endedAt,
        durationSeconds = durationSeconds
    )
}