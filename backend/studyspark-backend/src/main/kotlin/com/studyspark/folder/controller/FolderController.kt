package com.studyspark.folder.controller

import com.studyspark.common.userId
import com.studyspark.folder.dto.FolderRequest
import com.studyspark.folder.dto.FolderResponse
import com.studyspark.folder.service.FolderService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/folders")
class FolderController(
    private val folderService: FolderService
) {

    @PostMapping
    fun createFolder(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: FolderRequest
    ): ResponseEntity<FolderResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(folderService.createFolder(jwt.userId(), request))

    @GetMapping
    fun getFolders(@AuthenticationPrincipal jwt: Jwt): List<FolderResponse> =
        folderService.getFolders(jwt.userId())

    @GetMapping("/{id}")
    fun getFolder(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): FolderResponse =
        folderService.getFolder(jwt.userId(), id)

    @PutMapping("/{id}")
    fun renameFolder(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: FolderRequest
    ): FolderResponse =
        folderService.renameFolder(jwt.userId(), id, request)

    @DeleteMapping("/{id}")
    fun deleteFolder(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        folderService.deleteFolder(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }
}