package com.studyspark.analytics.dto

import java.time.OffsetDateTime
import java.util.UUID

data class SessionResponse(
    val id: UUID,
    val materialId: UUID?,
    val startedAt: OffsetDateTime,
    val endedAt: OffsetDateTime?,
    val durationSeconds: Int
)