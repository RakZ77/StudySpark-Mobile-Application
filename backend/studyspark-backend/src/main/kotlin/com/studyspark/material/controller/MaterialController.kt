package com.studyspark.material.controller

import com.studyspark.common.userId
import com.studyspark.material.dto.MaterialResponse
import com.studyspark.material.service.MaterialService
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

@RestController
class MaterialController(
    private val materialService: MaterialService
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
}