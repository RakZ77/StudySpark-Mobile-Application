package com.studyspark.analytics.dto

import java.time.OffsetDateTime
import java.util.UUID

data class MasteryResponse(
    val materialId: UUID,
    val title: String,
    val masteryLevel: Double,
    val totalAnswers: Int,
    val correctAnswers: Int,
    val lastStudiedAt: OffsetDateTime?
)