package com.studyspark.ai.controller

import com.studyspark.ai.dto.ConversationResponse
import com.studyspark.ai.dto.CreateConversationRequest
import com.studyspark.ai.dto.MessageResponse
import com.studyspark.ai.dto.SendMessageRequest
import com.studyspark.ai.service.ConversationService
import com.studyspark.common.userId
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/conversations")
class ConversationController(
    private val conversationService: ConversationService
) {

    @PostMapping
    fun createConversation(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateConversationRequest
    ): ResponseEntity<ConversationResponse> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(conversationService.createConversation(jwt.userId(), request))

    @GetMapping
    fun getConversations(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) materialId: UUID?
    ): List<ConversationResponse> =
        conversationService.getConversations(jwt.userId(), materialId)

    @GetMapping("/{id}/messages")
    fun getMessages(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): List<MessageResponse> =
        conversationService.getMessages(jwt.userId(), id)

    @PostMapping("/{id}/messages")
    fun sendMessage(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: SendMessageRequest
    ): ResponseEntity<MessageResponse> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(conversationService.sendMessage(jwt.userId(), id, request))

    @DeleteMapping("/{id}")
    fun deleteConversation(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        conversationService.deleteConversation(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }
}