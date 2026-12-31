package com.studyspark.material.repository

import com.studyspark.material.entity.StudyMaterialEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface FolderMaterialCount {
    val folderId: UUID
    val total: Long
}

interface StudyMaterialRepository : JpaRepository<StudyMaterialEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): StudyMaterialEntity?

    fun findAllByFolderIdAndUserIdOrderByCreatedAtDesc(folderId: UUID, userId: UUID): List<StudyMaterialEntity>

    @Query("select m.storagePath from StudyMaterialEntity m "
            + "where m.folderId = :folderId and m.userId = :userId and m.storagePath is not null")
    fun findStoragePathsByFolderIdAndUserId(
        @Param("folderId") folderId: UUID,
        @Param("userId") userId: UUID
    ): List<String>

    @Modifying
    @Query("update StudyMaterialEntity m set m.extractionStatus = 'failed' where m.extractionStatus = 'processing'")
    fun markProcessingAsFailed(): Int

    fun countByUserId(userId: UUID): Long

    fun countByFolderId(folderId: UUID): Long

    @Query(
        "select m.folderId as folderId, count(m) as total from StudyMaterialEntity m " +
                "where m.folderId in :folderIds group by m.folderId"
    )
    fun countByFolderIds(@Param("folderIds") folderIds: Collection<UUID>): List<FolderMaterialCount>
}