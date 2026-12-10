package com.studyspark.auth.dto

import com.studyspark.user.dto.UserResponse

data class AuthResponse (
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long,
    val user: UserResponse
)