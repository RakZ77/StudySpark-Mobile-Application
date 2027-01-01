package kh.edu.rupp.studyspark.feature.material.data

import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface MaterialApi {

    @GET("api/folders/{folderId}/materials")
    suspend fun getMaterials(@Path("folderId") folderId: String): List<MaterialResponse>

    @GET("api/materials/{id}")
    suspend fun getMaterial(@Path("id") id: String): MaterialResponse

    @Multipart
    @POST("api/folders/{folderId}/materials")
    suspend fun uploadMaterial(
        @Path("folderId") folderId: String,
        @Part file: MultipartBody.Part
    ): MaterialResponse

    /** Asks the backend to read the file again. It answers 202 and works in the background. */
    @POST("api/materials/{id}/extract")
    suspend fun retryExtraction(@Path("id") id: String)
}