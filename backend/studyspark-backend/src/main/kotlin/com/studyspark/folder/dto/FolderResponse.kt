package com.studyspark.folder.dto

import java.time.OffsetDateTime
import java.util.UUID

data class FolderResponse(
    val id: UUID,
    val name: String,
    val materialCount: Long,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime
)