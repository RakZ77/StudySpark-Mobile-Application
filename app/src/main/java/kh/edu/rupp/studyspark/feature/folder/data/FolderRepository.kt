package kh.edu.rupp.studyspark.feature.folder.data

import kh.edu.rupp.studyspark.core.network.safeApiCall
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepository @Inject constructor(
    private val folderApi: FolderApi
) {

    suspend fun getFolders(): Result<List<FolderResponse>> =
        safeApiCall { folderApi.getFolders() }

    suspend fun createFolder(name: String): Result<FolderResponse> =
        safeApiCall { folderApi.createFolder(FolderRequest(name.trim())) }

    suspend fun renameFolder(id: String, name: String): Result<FolderResponse> =
        safeApiCall { folderApi.renameFolder(id, FolderRequest(name.trim())) }

    suspend fun deleteFolder(id: String): Result<Unit> =
        safeApiCall { folderApi.deleteFolder(id) }
}