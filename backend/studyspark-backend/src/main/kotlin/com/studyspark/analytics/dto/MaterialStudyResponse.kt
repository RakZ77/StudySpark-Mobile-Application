package com.studyspark.analytics.dto

import java.util.UUID

data class MaterialStudyResponse (
    val materialId: UUID,
    val title: String,
    val totalSeconds: Long,
    val sessionCount: Long
)