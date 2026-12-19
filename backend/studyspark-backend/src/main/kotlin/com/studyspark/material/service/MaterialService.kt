package com.studyspark.material.service

import com.studyspark.common.exception.BadRequestException
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.common.storage.FileStorageService
import com.studyspark.folder.repository.FolderRepository
import com.studyspark.material.dto.MaterialResponse
import com.studyspark.material.entity.StudyMaterialEntity
import com.studyspark.material.repository.StudyMaterialRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.core.io.FileSystemResource
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@Service
class MaterialService(
    private val materialRepository: StudyMaterialRepository,
    private val folderRepository: FolderRepository,
    private val fileStorageService: FileStorageService,
    private val eventPublisher: ApplicationEventPublisher
) {

    @Transactional
    fun uploadMaterial(userId: UUID, folderId: UUID, file: MultipartFile, title: String?): MaterialResponse {
        requireOwnedFolder(userId, folderId)

        if (file.isEmpty) {
            throw BadRequestException("File is empty")
        }

        val header = file.inputStream.use { it.readNBytes(8) }
        val fileType = SupportedFileType.detect(header)
            ?: throw BadRequestException("Unsupported file type. Only PDF, JPEG and PNG are allowed")

        val originalName = file.originalFilename
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.takeIf { it.isNotBlank() }
            ?.take(255)

        val finalTitle = (title?.trim()?.takeIf { it.isNotEmpty() }
            ?: originalName?.substringBeforeLast('.')
            ?: "Untitled")
        if (finalTitle.length > 255) {
            throw BadRequestException("Title must be at most 255 characters")
        }

        val storagePath = fileStorageService.store(file, "materials/$userId", fileType.extension)

        try {
            val material = materialRepository.saveAndFlush(
                StudyMaterialEntity(
                    userId = userId,
                    folderId = folderId,
                    title = finalTitle,
                    materialType = fileType.materialType,
                    originalFileName = originalName,
                    storagePath = storagePath,
                    mimeType = fileType.mimeType,
                    fileSizeBytes = file.size
                )
            )
            eventPublisher.publishEvent(ExtractionRequestedEvent(userId, requireNotNull(material.id)))
            return material.toResponse()
        } catch (ex: RuntimeException) {
            fileStorageService.delete(storagePath)
            throw ex
        }
    }

    @Transactional(readOnly = true)
    fun getMaterials(userId: UUID, folderId: UUID): List<MaterialResponse> {
        requireOwnedFolder(userId, folderId)
        return materialRepository.findAllByFolderIdAndUserIdOrderByCreatedAtDesc(folderId, userId)
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun getMaterial(userId: UUID, materialId: UUID): MaterialResponse =
        findOwnedMaterial(userId, materialId).toResponse()

    @Transactional(readOnly = true)
    fun getMaterialFile(userId: UUID, materialId: UUID): MaterialFile {
        val material = findOwnedMaterial(userId, materialId)
        val storagePath = material.storagePath
            ?: throw ResourceNotFoundException("This material has no file")

        val resource = FileSystemResource(fileStorageService.resolve(storagePath))
        if (!resource.exists()) {
            throw ResourceNotFoundException("File not found")
        }

        return MaterialFile(
            resource = resource,
            mimeType = material.mimeType ?: "application/octet-stream",
            fileName = material.originalFileName ?: "material"
        )
    }


    fun deleteMaterial(userId: UUID, materialId: UUID){
        val material = findOwnedMaterial(userId, materialId)

        materialRepository.delete(material)
        material.storagePath?.let { fileStorageService.deleteAfterCommit(listOf(it)) }
    }

    private fun requireOwnedFolder(userId: UUID, folderId: UUID) {
        folderRepository.findByIdAndUserId(folderId, userId)
            ?: throw ResourceNotFoundException("Folder not found")
    }

    private fun findOwnedMaterial(userId: UUID, materialId: UUID): StudyMaterialEntity =
        materialRepository.findByIdAndUserId(materialId, userId)
            ?: throw ResourceNotFoundException("Material not found")

    private fun StudyMaterialEntity.toResponse() = MaterialResponse(
        id = requireNotNull(id),
        folderId = folderId,
        title = title,
        materialType = materialType,
        originalFileName = originalFileName,
        mimeType = mimeType,
        fileSizeBytes = fileSizeBytes,
        processingStatus = processingStatus,
        extractionStatus = extractionStatus,
        createdAt = requireNotNull(createdAt),
        updatedAt = requireNotNull(updatedAt)
    )

}