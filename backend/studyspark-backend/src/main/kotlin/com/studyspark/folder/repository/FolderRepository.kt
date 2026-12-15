package com.studyspark.folder.repository

import com.studyspark.folder.entity.FolderEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FolderRepository : JpaRepository<FolderEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): FolderEntity?

    fun findAllByUserIdAndParentFolderIdIsNullOrderByNameAsc(userId: UUID): List<FolderEntity>

    fun existsByUserIdAndParentFolderIdIsNullAndNameIgnoreCase(userId: UUID, name: String): Boolean

    fun existsByUserIdAndParentFolderIdIsNullAndNameIgnoreCaseAndIdNot(
        userId: UUID,
        name: String,
        id: UUID
    ): Boolean
}