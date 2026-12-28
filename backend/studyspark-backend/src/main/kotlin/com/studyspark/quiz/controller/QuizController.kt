package com.studyspark.quiz.controller

import com.studyspark.common.userId
import com.studyspark.quiz.dto.GenerateQuizRequest
import com.studyspark.quiz.dto.QuizDetailResponse
import com.studyspark.quiz.dto.QuizSummaryResponse
import com.studyspark.quiz.service.QuizGenerationService
import com.studyspark.quiz.service.QuizService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
class QuizController(
    private val quizService: QuizService,
    private val quizGenerationService: QuizGenerationService
) {

    @PostMapping("/api/materials/{materialId}/quizzes/generate")
    fun generateQuiz(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable materialId: UUID,
        @Valid @RequestBody(required = false) request: GenerateQuizRequest?
    ): ResponseEntity<QuizDetailResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            quizGenerationService.generate(jwt.userId(), materialId, request ?: GenerateQuizRequest())
        )

    @GetMapping("/api/quizzes")
    fun getQuizzes(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) materialId: UUID?
    ): List<QuizSummaryResponse> =
        quizService.getQuizzes(jwt.userId(), materialId)

    @GetMapping("/api/quizzes/{id}")
    fun getQuiz(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): QuizDetailResponse =
        quizService.getQuiz(jwt.userId(), id)

    @DeleteMapping("/api/quizzes/{id}")
    fun deleteQuiz(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): ResponseEntity<Void> {
        quizService.deleteQuiz(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }
}