package kh.edu.rupp.studyspark.feature.auth.data

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val email: String, val password: String, val fullName: String? = null)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class UserResponse(val id: String, val email: String, val fullName: String? = null)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long = 0,
    val user: UserResponse
)