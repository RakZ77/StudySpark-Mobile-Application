package com.studyspark.auth.service

import com.studyspark.auth.dto.AuthResponse
import com.studyspark.auth.dto.LoginRequest
import com.studyspark.auth.dto.RefreshTokenRequest
import com.studyspark.auth.dto.RegisterRequest
import com.studyspark.common.exception.EmailAlreadyExistsException
import com.studyspark.common.exception.InvalidCredentialsException
import com.studyspark.common.exception.InvalidTokenException
import com.studyspark.security.JwtProperties
import com.studyspark.security.JwtService
import com.studyspark.user.dto.UserResponse
import com.studyspark.user.entity.UserEntity
import com.studyspark.user.entity.UserProfileEntity
import com.studyspark.user.entity.UserSettingsEntity
import com.studyspark.user.repository.UserProfileRepository
import com.studyspark.user.repository.UserRepository
import com.studyspark.user.repository.UserSettingsRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val userProfileRepository: UserProfileRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val refreshTokenService: RefreshTokenService,
    private val jwtProperties: JwtProperties
) {

    @Transactional
    fun register(request: RegisterRequest): UserResponse {
        val email = request.email.trim().lowercase()

        if (userRepository.existsByEmail(email)) {
            throw EmailAlreadyExistsException(email)
        }

        val hash = requireNotNull(passwordEncoder.encode(request.password)) {
            "Password encoding failed"
        }
        val user = userRepository.save(UserEntity(email = email, passwordHash = hash))
        val userId = requireNotNull(user.id)

        val fullName = request.fullName?.trim()?.takeIf { it.isNotEmpty() }
        userProfileRepository.save(UserProfileEntity(userId = userId, fullName = fullName))
        userSettingsRepository.save(UserSettingsEntity(userId = userId))

        return UserResponse(id = userId, email = user.email, fullName = fullName)
    }

    @Transactional
    fun login(request: LoginRequest): AuthResponse {
        val email = request.email.trim().lowercase()

        val user = userRepository.findByEmail(email)

        if (user == null || !passwordEncoder.matches(request.password, user.passwordHash)) {
            throw InvalidCredentialsException()
        }

        return buildAuthResponse(user)
    }

    @Transactional
    fun refresh(request: RefreshTokenRequest): AuthResponse {
        val stored = refreshTokenService.validate(request.refreshToken)
        val user = userRepository.findById(stored.userId).orElseThrow{ InvalidTokenException() }

        refreshTokenService.revoke(stored)
        return buildAuthResponse(user)
    }

    @Transactional
    fun logout(request: RefreshTokenRequest) {
        refreshTokenService.revokedIfActive(request.refreshToken)
    }

    private fun buildAuthResponse(user: UserEntity): AuthResponse {
        val userId = requireNotNull(user.id)
        val fullName = userProfileRepository.findByUserId(userId)?.fullName

        return AuthResponse(
            accessToken = jwtService.generateAccessToken(userId, user.email),
            refreshToken = refreshTokenService.createRefreshToken(userId),
            expiresInSeconds = jwtProperties.accessTokenMinutes * 60,
            user = UserResponse(id = userId, email = user.email, fullName = fullName)
        )
    }
}