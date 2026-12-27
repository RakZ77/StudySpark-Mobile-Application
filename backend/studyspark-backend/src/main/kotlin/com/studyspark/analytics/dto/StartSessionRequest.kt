package com.studyspark.analytics.dto

import java.util.UUID

data class StartSessionRequest(
    val materialId: UUID? = null
)