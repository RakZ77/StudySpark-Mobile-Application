package com.studyspark.material.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "study_materials")
class StudyMaterialEntity(

    @Column(name = "user_id", nullable = false, updatable = false)
    var userId: UUID,

    @Column(name = "folder_id", nullable = false)
    var folderId: UUID,

    @Column(name = "title", nullable = false, length = 255)
    var title: String,

    @Column(name = "material_type", nullable = false, length = 30)
    var materialType: String,

    @Column(name = "original_file_name", length = 255)
    var originalFileName: String?,

    @Column(name = "storage_path")
    var storagePath: String?,

    @Column(name = "mime_type", length = 100)
    var mimeType: String?,

    @Column(name = "file_size_bytes")
    var fileSizeBytes: Long?,

    @Column(name = "processing_status", nullable = false, length = 30)
    var processingStatus: String = "uploaded",

    @Column(name = "extraction_status", nullable = false, length = 30)
    var extractionStatus: String = "pending",

    @Column(name = "extracted_text", columnDefinition = "text")
    var extractedText: String? = null,
) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime? = null

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime? = null
}