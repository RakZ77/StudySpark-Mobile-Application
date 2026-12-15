package com.studyspark.folder.service

import com.studyspark.common.exception.FolderNameAlreadyExistsException
import com.studyspark.common.exception.ResourceNotFoundException
import com.studyspark.folder.dto.FolderRequest
import com.studyspark.folder.dto.FolderResponse
import com.studyspark.folder.entity.FolderEntity
import com.studyspark.folder.repository.FolderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class FolderService(
    private val folderRepository: FolderRepository
) {

    @Transactional
    fun createFolder(userId: UUID, request: FolderRequest): FolderResponse {
        val name = request.name.trim()

        if (folderRepository.existsByUserIdAndParentFolderIdIsNullAndNameIgnoreCase(userId, name)) {
            throw FolderNameAlreadyExistsException(name)
        }

        val folder = folderRepository.saveAndFlush(FolderEntity(userId = userId, name = name))
        return folder.toResponse()
    }

    @Transactional(readOnly = true)
    fun getFolders(userId: UUID): List<FolderResponse> =
        folderRepository.findAllByUserIdAndParentFolderIdIsNullOrderByNameAsc(userId)
            .map { it.toResponse() }

    @Transactional(readOnly = true)
    fun getFolder(userId: UUID, folderId: UUID): FolderResponse =
        findOwnedFolder(userId, folderId).toResponse()

    @Transactional
    fun renameFolder(userId: UUID, folderId: UUID, request: FolderRequest): FolderResponse {
        val folder = findOwnedFolder(userId, folderId)
        val name = request.name.trim()

        if (folderRepository.existsByUserIdAndParentFolderIdIsNullAndNameIgnoreCaseAndIdNot(userId, name, folderId)) {
            throw FolderNameAlreadyExistsException(name)
        }

        folder.name = name
        return folderRepository.saveAndFlush(folder).toResponse()
    }

    @Transactional
    fun deleteFolder(userId: UUID, folderId: UUID) {
        folderRepository.delete(findOwnedFolder(userId, folderId))
    }

    private fun findOwnedFolder(userId: UUID, folderId: UUID): FolderEntity =
        folderRepository.findByIdAndUserId(folderId, userId)
            ?: throw ResourceNotFoundException("Folder not found")

    private fun FolderEntity.toResponse() = FolderResponse(
        id = requireNotNull(id),
        name = name,
        createdAt = requireNotNull(createdAt),
        updatedAt = requireNotNull(updatedAt)
    )
}