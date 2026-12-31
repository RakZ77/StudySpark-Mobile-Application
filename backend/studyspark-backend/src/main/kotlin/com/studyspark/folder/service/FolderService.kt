package com.studyspark.folder.service

import com.studyspark.common.exception.FolderNameAlreadyExistsException
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.common.storage.FileStorageService
import com.studyspark.folder.dto.FolderRequest
import com.studyspark.folder.dto.FolderResponse
import com.studyspark.folder.entity.FolderEntity
import com.studyspark.folder.repository.FolderRepository
import com.studyspark.material.repository.StudyMaterialRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class FolderService(
    private val folderRepository: FolderRepository,
    private val materialRepository: StudyMaterialRepository,
    private val fileStorageService: FileStorageService
) {

    @Transactional
    fun createFolder(userId: UUID, request: FolderRequest): FolderResponse {
        val name = request.name.trim()

        if (folderRepository.existsByUserIdAndParentFolderIdIsNullAndNameIgnoreCase(userId, name)) {
            throw FolderNameAlreadyExistsException(name)
        }

        val folder = folderRepository.saveAndFlush(FolderEntity(userId = userId, name = name))
        return folder.toResponse(0)
    }

    @Transactional(readOnly = true)
    fun getFolders(userId: UUID): List<FolderResponse> {
        val folders = folderRepository.findAllByUserIdAndParentFolderIdIsNullOrderByNameAsc(userId)
        if (folders.isEmpty()) return emptyList()

        val counts = materialRepository.countByFolderIds(folders.map { requireNotNull(it.id) })
            .associate { it.folderId to it.total }
        return folders.map { it.toResponse(counts[it.id] ?: 0L) }
    }

    @Transactional(readOnly = true)
    fun getFolder(userId: UUID, folderId: UUID): FolderResponse =
        findOwnedFolder(userId, folderId).toResponse(materialRepository.countByFolderId(folderId))

    @Transactional
    fun renameFolder(userId: UUID, folderId: UUID, request: FolderRequest): FolderResponse {
        val folder = findOwnedFolder(userId, folderId)
        val name = request.name.trim()

        if (folderRepository.existsByUserIdAndParentFolderIdIsNullAndNameIgnoreCaseAndIdNot(userId, name, folderId)) {
            throw FolderNameAlreadyExistsException(name)
        }

        folder.name = name
        return folderRepository.saveAndFlush(folder)
            .toResponse(materialRepository.countByFolderId(folderId))
    }

    @Transactional
    fun deleteFolder(userId: UUID, folderId: UUID) {
        val folder = findOwnedFolder(userId, folderId)

        // Collect the file paths BEFORE deleting: the database cascade removes the material rows.
        val storagePaths = materialRepository.findStoragePathsByFolderIdAndUserId(folderId, userId)

        folderRepository.delete(folder)
        fileStorageService.deleteAfterCommit(storagePaths)
    }

    private fun findOwnedFolder(userId: UUID, folderId: UUID): FolderEntity =
        folderRepository.findByIdAndUserId(folderId, userId)
            ?: throw ResourceNotFoundException("Folder not found")

    private fun FolderEntity.toResponse(materialCount: Long) = FolderResponse(
        id = requireNotNull(id),
        name = name,
        materialCount = materialCount,
        createdAt = requireNotNull(createdAt),
        updatedAt = requireNotNull(updatedAt)
    )
}