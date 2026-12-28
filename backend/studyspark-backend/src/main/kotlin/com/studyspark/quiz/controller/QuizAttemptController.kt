package com.studyspark.quiz.controller

import com.studyspark.common.userId
import com.studyspark.quiz.dto.AttemptResponse
import com.studyspark.quiz.dto.AttemptResultResponse
import com.studyspark.quiz.dto.SubmitAttemptRequest
import com.studyspark.quiz.service.QuizAttemptService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
class QuizAttemptController(
    private val quizAttemptService: QuizAttemptService
) {

    @PostMapping("/api/quizzes/{quizId}/attempts")
    fun startAttempt(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable quizId: UUID
    ): ResponseEntity<AttemptResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(quizAttemptService.startAttempt(jwt.userId(), quizId))

    @GetMapping("/api/quizzes/{quizId}/attempts")
    fun getAttempts(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable quizId: UUID
    ): List<AttemptResponse> =
        quizAttemptService.getAttempts(jwt.userId(), quizId)

    @PostMapping("/api/quiz-attempts/{id}/submit")
    fun submitAttempt(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: SubmitAttemptRequest
    ): AttemptResultResponse =
        quizAttemptService.submitAttempt(jwt.userId(), id, request)

    @GetMapping("/api/quiz-attempts/{id}")
    fun getResult(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): AttemptResultResponse =
        quizAttemptService.getResult(jwt.userId(), id)
}