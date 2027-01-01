package kh.edu.rupp.studyspark.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LoginKey: NavKey
@Serializable data object RegisterKey: NavKey
@Serializable data object HomeKey: NavKey
@Serializable data object ProfileKey: NavKey
@Serializable data object FolderListKey : NavKey
@Serializable data class MaterialListKey(val folderId: String, val folderName: String) : NavKey
@Serializable data class AddMaterialKey(val folderId: String, val folderName: String) : NavKey
@Serializable data class ProcessingKey(val materialId: String) : NavKey