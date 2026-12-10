package com.studyspark.auth.service

import com.studyspark.auth.entity.RefreshTokenEntity
import com.studyspark.auth.repository.RefreshTokenRepository
import com.studyspark.security.JwtProperties
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.OffsetDateTime
import java.util.Base64
import java.util.UUID

@Service
class RefreshTokenService(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val properties: JwtProperties
) {
    private val secureRandom = SecureRandom()

    // Creates a token, stores only its hash, and returns the raw value to send to the app.
    fun createRefreshToken(userId: UUID): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        val rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

        refreshTokenRepository.save(
            RefreshTokenEntity(
                userId = userId,
                tokenHash = hash(rawToken),
                expiresAt = OffsetDateTime.now().plusDays(properties.refreshTokenDays)
            )
        )
        return rawToken
    }

    fun hash(rawToken: String) =
        MessageDigest.getInstance("SHA-256")
            .digest(rawToken.toByteArray())
            .joinToString("") { "%02x".format(it) }
}