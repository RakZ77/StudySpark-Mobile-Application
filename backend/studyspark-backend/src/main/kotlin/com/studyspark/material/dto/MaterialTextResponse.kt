package com.studyspark.material.dto

import java.util.UUID

data class MaterialTextResponse(
    val id: UUID,
    val extractionStatus: String,
    val extractedText: String?
)