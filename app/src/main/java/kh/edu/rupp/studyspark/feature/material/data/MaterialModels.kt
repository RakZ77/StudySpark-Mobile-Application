package kh.edu.rupp.studyspark.feature.material.data

import kotlinx.serialization.Serializable

@Serializable
data class MaterialResponse(
    val id: String,
    val folderId: String,
    val title: String,
    val materialType: String, // "pdf", "image" or "text_note"
    val originalFileName: String? = null,
    val mimeType: String? = null,
    val fileSizeBytes: Long? = null,
    val processingStatus: String = "",
    val extractionStatus: String = "pending", // pending, processing, completed, failed, not_required
    val createdAt: String = "",
    val updatedAt: String = ""
)

/** True while the backend is still reading the file. */
fun MaterialResponse.isInProgress(): Boolean =
    extractionStatus == "pending" || extractionStatus == "processing"

/** True when the text is available for the AI features. */
fun MaterialResponse.isReady(): Boolean =
    extractionStatus == "completed" || extractionStatus == "not_required"