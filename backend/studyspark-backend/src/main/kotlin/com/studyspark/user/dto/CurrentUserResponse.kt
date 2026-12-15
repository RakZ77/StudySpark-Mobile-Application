package com.studyspark.user.dto

import java.util.UUID

data class CurrentUserResponse (
    val id: UUID,
    val email: String,
    val fullName: String?,
    val avatarUrl: String?,
    val settings: UserSettingsResponse
)