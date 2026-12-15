package com.studyspark.user.dto

import jakarta.validation.constraints.Size

data class UpdateProfileRequest(

    @field:Size(max = 100, message = "Full name must be at most 100 characters")
    val fullName: String? = null
)