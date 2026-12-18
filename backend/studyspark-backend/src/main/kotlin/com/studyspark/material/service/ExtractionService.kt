package com.studyspark.material.service

import com.studyspark.ai.client.GeminiClient
import com.studyspark.common.exception.AiServiceException
import com.studyspark.common.exception.BadRequestException
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.common.storage.FileStorageService
import com.studyspark.material.dto.MaterialTextResponse
import com.studyspark.material.entity.StudyMaterialEntity
import com.studyspark.material.repository.StudyMaterialRepository
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.util.UUID

@Service
class ExtractionService(
    private val materialRepository: StudyMaterialRepository,
    private val fileStorageService: FileStorageService,
    private val geminiClient: GeminiClient
) {

    // Deliberately NOT @Transactional: the Gemini call can take many seconds, and we must not
    // hold a database transaction open while waiting for an external service.
    fun extractWithGemini(userId: UUID, materialId: UUID): MaterialTextResponse {
        val material = findOwnedMaterial(userId, materialId)

        val storagePath = material.storagePath
            ?: throw BadRequestException("This material has no file to extract text from")
        val mimeType = material.mimeType
            ?: throw BadRequestException("This material has no file type")

        val path = fileStorageService.resolve(storagePath)
        if (!Files.exists(path)) {
            throw ResourceNotFoundException("File not found")
        }

        material.extractionStatus = "processing"
        materialRepository.saveAndFlush(material)

        try {
            material.extractedText = geminiClient.extractText(Files.readAllBytes(path), mimeType)
            material.extractionStatus = "completed"
        } catch (ex: AiServiceException) {
            material.extractionStatus = "failed"
            materialRepository.saveAndFlush(material)
            throw ex
        }

        materialRepository.saveAndFlush(material)
        return material.toTextResponse()
    }

    fun getText(userId: UUID, materialId: UUID): MaterialTextResponse =
        findOwnedMaterial(userId, materialId).toTextResponse()

    private fun findOwnedMaterial(userId: UUID, materialId: UUID): StudyMaterialEntity =
        materialRepository.findByIdAndUserId(materialId, userId)
            ?: throw ResourceNotFoundException("Material not found")

    private fun StudyMaterialEntity.toTextResponse() = MaterialTextResponse(
        id = requireNotNull(id),
        extractionStatus = extractionStatus,
        extractedText = extractedText
    )
}