package com.studyspark.user.controller

import com.studyspark.user.dto.ChangePasswordRequest
import com.studyspark.user.dto.CurrentUserResponse
import com.studyspark.user.dto.UpdateProfileRequest
import com.studyspark.user.dto.UpdateSettingsRequest
import com.studyspark.user.service.UserService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/users/me")
class UserController(
    private val userService: UserService
) {

    @GetMapping
    fun getCurrentUser(@AuthenticationPrincipal jwt: Jwt): CurrentUserResponse =
        userService.getCurrentUser(jwt.userId())

    @PutMapping("/profile")
    fun updateProfile(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: UpdateProfileRequest
    ): CurrentUserResponse =
        userService.updateProfile(jwt.userId(), request)

    @PatchMapping("/settings")
    fun updateSettings(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: UpdateSettingsRequest
    ): CurrentUserResponse =
        userService.updateSettings(jwt.userId(), request)

    @PutMapping("/password")
    fun changePassword(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: ChangePasswordRequest
    ): ResponseEntity<Void> {
        userService.changePassword(jwt.userId(), request)
        return ResponseEntity.noContent().build()
    }
}

private fun Jwt.userId(): UUID = UUID.fromString(this.subject)