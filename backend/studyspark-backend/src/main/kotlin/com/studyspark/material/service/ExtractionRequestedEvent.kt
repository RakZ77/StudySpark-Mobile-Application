package com.studyspark.material.service

import java.util.UUID

data class ExtractionRequestedEvent(
    val userId: UUID,
    val materialId: UUID
)