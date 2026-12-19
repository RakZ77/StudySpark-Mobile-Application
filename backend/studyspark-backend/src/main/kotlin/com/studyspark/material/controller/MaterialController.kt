package com.studyspark.material.controller

import com.studyspark.common.userId
import com.studyspark.material.dto.MaterialResponse
import com.studyspark.material.dto.MaterialTextResponse
import com.studyspark.material.service.ExtractionService
import com.studyspark.material.service.MaterialService
import org.apache.catalina.loader.ResourceEntry
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID
import org.springframework.core.io.Resource
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.web.bind.annotation.DeleteMapping
import java.nio.charset.StandardCharsets

@RestController
class MaterialController(
    private val materialService: MaterialService,
    private val extractionService: ExtractionService
) {

    @PostMapping("/api/folders/{folderId}/materials", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun uploadMaterial(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable folderId: UUID,
        @RequestParam("file") file: MultipartFile,
        @RequestParam("title", required = false) title: String?
    ): ResponseEntity<MaterialResponse> =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(materialService.uploadMaterial(jwt.userId(), folderId, file, title))

    @GetMapping("/api/folders/{folderId}/materials")
    fun getMaterials(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable folderId: UUID
    ): List<MaterialResponse> =
        materialService.getMaterials(jwt.userId(), folderId)

    @GetMapping("/api/materials/{id}")
    fun getMaterial(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): MaterialResponse =
        materialService.getMaterial(jwt.userId(), id)

    @GetMapping("/api/materials/{id}/file")
    fun downloadFile(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<Resource> {
        val file = materialService.getMaterialFile(jwt.userId(), id)

        val disposition = ContentDisposition.inline()
            .filename(file.fileName, StandardCharsets.UTF_8)
            .build()

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(file.mimeType))
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
            .body(file.resource)
    }

    @DeleteMapping("/api/materials/{id}")
    fun deleteMaterial(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<Void> {
        materialService.deleteMaterial(jwt.userId(), id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/api/materials/{id}/extract")
    fun requestExtraction(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<MaterialTextResponse> =
        ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(extractionService.requestExtraction(jwt.userId(), id))

    @GetMapping("/api/materials/{id}/text")
    fun getText(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): MaterialTextResponse =
        extractionService.getText(jwt.userId(), id)
}