package com.studyspark.material.dto

import java.time.OffsetDateTime
import java.util.UUID

data class MaterialResponse(
    val id: UUID,
    val folderId: UUID,
    val title: String,
    val materialType: String,
    val originalFileName: String?,
    val mimeType: String?,
    val fileSizeBytes: Long?,
    val processingStatus: String,
    val extractionStatus: String,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
)