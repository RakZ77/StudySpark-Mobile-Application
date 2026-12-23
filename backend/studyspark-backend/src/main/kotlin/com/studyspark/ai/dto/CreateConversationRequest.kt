package com.studyspark.ai.dto

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.util.UUID

data class CreateConversationRequest(

    @field:NotNull(message = "materialId is required")
    val materialId: UUID? = null,

    @field:Size(max = 255, message = "Title must be at most 255 characters")
    val title: String? = null
)