package com.studyspark.user.service

import com.studyspark.auth.service.RefreshTokenService
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.common.exception.WrongPasswordException
import com.studyspark.user.dto.ChangePasswordRequest
import com.studyspark.user.dto.CurrentUserResponse
import com.studyspark.user.dto.UpdateProfileRequest
import com.studyspark.user.dto.UpdateSettingsRequest
import com.studyspark.user.dto.UserSettingsResponse
import com.studyspark.user.entity.UserEntity
import com.studyspark.user.entity.UserProfileEntity
import com.studyspark.user.entity.UserSettingsEntity
import com.studyspark.user.repository.UserProfileRepository
import com.studyspark.user.repository.UserRepository
import com.studyspark.user.repository.UserSettingsRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userProfileRepository: UserProfileRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val passwordEncoder: PasswordEncoder,
    private val refreshTokenService: RefreshTokenService
) {

    @Transactional(readOnly = true)
    fun getCurrentUser(userId: UUID): CurrentUserResponse {
        return toResponse(findUser(userId), findProfile(userId), findSettings(userId))
    }

    @Transactional
    fun updateProfile(userId: UUID, request: UpdateProfileRequest): CurrentUserResponse {
        val user = findUser(userId)
        val profile = findProfile(userId)

        profile.fullName = request.fullName?.trim()?.takeIf { it.isNotEmpty() }
        userProfileRepository.save(profile)

        return toResponse(user, profile, findSettings(userId))
    }

    @Transactional
    fun updateSettings(userId: UUID, request: UpdateSettingsRequest): CurrentUserResponse {
        val user = findUser(userId)
        val settings = findSettings(userId)

        request.dailyStudyGoal?.let { settings.dailyStudyGoal = it }
        request.notificationsEnabled?.let { settings.notificationsEnabled = it }
        request.theme?.let { settings.theme = it }
        userSettingsRepository.save(settings)

        return toResponse(user, findProfile(userId), settings)
    }

    @Transactional
    fun changePassword(userId: UUID, request: ChangePasswordRequest) {
        val user = findUser(userId)

        if (!passwordEncoder.matches(request.currentPassword, user.passwordHash)) {
            throw WrongPasswordException()
        }

        user.passwordHash = requireNotNull(passwordEncoder.encode(request.newPassword)) {
            "Password encoding failed"
        }
        userRepository.save(user)

        refreshTokenService.revokeAllForUser(userId)
    }

    private fun findUser(userId: UUID): UserEntity =
        userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found") }

    private fun findProfile(userId: UUID): UserProfileEntity =
        userProfileRepository.findByUserId(userId)
            ?: throw ResourceNotFoundException("User profile not found")

    private fun findSettings(userId: UUID): UserSettingsEntity =
        userSettingsRepository.findByUserId(userId)
            ?: throw ResourceNotFoundException("User settings not found")

    private fun toResponse(
        user: UserEntity,
        profile: UserProfileEntity,
        settings: UserSettingsEntity
    ) = CurrentUserResponse(
        id = requireNotNull(user.id),
        email = user.email,
        fullName = profile.fullName,
        avatarUrl = profile.avatarUrl,
        settings = UserSettingsResponse(
            dailyStudyGoal = settings.dailyStudyGoal,
            notificationsEnabled = settings.notificationsEnabled,
            theme = settings.theme
        )
    )
}