package com.studyspark.user.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern

data class UpdateSettingsRequest(

    @field:Min(value = 1, message = "Daily study goal must be at least 1")
    @field:Max(value = 1440, message = "Daily study goal cannot exceed 1440")
    val dailyStudyGoal: Int? = null,

    val notificationsEnabled: Boolean? = null,

    @field:Pattern(regexp = "light|dark|system", message = "Theme must be light, dark or system")
    val theme: String? = null
)