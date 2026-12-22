package com.studyspark.ai.controller

import com.studyspark.ai.dto.SummaryRequest
import com.studyspark.ai.dto.SummaryResponse
import com.studyspark.ai.service.SummaryService
import com.studyspark.common.userId
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
class SummaryController(
    private val summaryService: SummaryService
) {

    @PostMapping("/api/materials/{materialId}/summaries")
    fun generateSummary(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable materialId: UUID,
        @Valid @RequestBody(required = false) request: SummaryRequest?
    ): SummaryResponse =
        summaryService.generateSummary(jwt.userId(), materialId, request ?: SummaryRequest())

    @GetMapping("/api/materials/{materialId}/summaries")
    fun getSummaries(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable materialId: UUID
    ): List<SummaryResponse> =
        summaryService.getSummaries(jwt.userId(), materialId)

    @DeleteMapping("/api/summaries/{id}")
    fun deleteSummary(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        summaryService.deleteSummary(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }
}