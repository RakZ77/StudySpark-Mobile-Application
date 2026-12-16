package com.studyspark.material.repository

import com.studyspark.material.entity.StudyMaterialEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface StudyMaterialRepository : JpaRepository<StudyMaterialEntity, UUID> {

    fun findByIdAndUserId(id: UUID, userId: UUID): StudyMaterialEntity?

    fun findAllByFolderIdAndUserIdOrderByCreatedAtDesc(folderId: UUID, userId: UUID): List<StudyMaterialEntity>
}