package com.studyspark.analytics.controller

import com.studyspark.analytics.dto.SessionResponse
import com.studyspark.analytics.dto.StartSessionRequest
import com.studyspark.analytics.service.StudySessionService
import com.studyspark.common.userId
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/study-sessions")
class StudySessionController (
    private val studySessionService: StudySessionService
){

    @PostMapping
    fun startSession(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestBody(required = true) request: StartSessionRequest?
    ): ResponseEntity<SessionResponse> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(studySessionService.startSession(jwt.userId(), request ?: StartSessionRequest()))

    @PostMapping("/{id}/end")
    fun endSession(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): SessionResponse =
        studySessionService.endSession(jwt.userId(), id)

    @GetMapping
    fun getSessions(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) materialId: UUID?,
        @RequestParam(defaultValue = "50") limit: Int
    ): List<SessionResponse> =
        studySessionService.getSessions(jwt.userId(), materialId, limit)
}