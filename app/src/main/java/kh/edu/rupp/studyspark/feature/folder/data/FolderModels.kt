package kh.edu.rupp.studyspark.feature.folder.data

import kotlinx.serialization.Serializable

@Serializable
data class FolderResponse(
    val id: String,
    val name: String,
    val materialCount: Long = 0,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class FolderRequest(val name: String)