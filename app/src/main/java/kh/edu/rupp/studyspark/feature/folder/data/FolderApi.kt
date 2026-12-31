package kh.edu.rupp.studyspark.feature.folder.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface FolderApi {

    @GET("api/folders")
    suspend fun getFolders(): List<FolderResponse>

    @POST("api/folders")
    suspend fun createFolder(@Body request: FolderRequest): FolderResponse

    @PUT("api/folders/{id}")
    suspend fun renameFolder(@Path("id") id: String, @Body request: FolderRequest): FolderResponse

    @DELETE("api/folders/{id}")
    suspend fun deleteFolder(@Path("id") id: String)
}