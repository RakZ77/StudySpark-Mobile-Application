package kh.edu.rupp.studyspark.feature.material.data

import android.net.Uri
import kh.edu.rupp.studyspark.core.network.ApiException
import kh.edu.rupp.studyspark.core.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

private const val MAX_UPLOAD_BYTES = 10L * 1024 * 1024
private val ALLOWED_TYPES = setOf("application/pdf", "image/jpeg", "image/png")

@Singleton
class MaterialRepository @Inject constructor(
    private val materialApi: MaterialApi,
    private val fileReader: FileReader
){

    suspend fun getMaterials(folderId: String): Result<List<MaterialResponse>> =
        safeApiCall { materialApi.getMaterials(folderId) }

    suspend fun getMaterial(id: String): Result<MaterialResponse> =
        safeApiCall { materialApi.getMaterial(id) }

    suspend fun retryExtraction(id: String): Result<Unit> =
        safeApiCall { materialApi.retryExtraction(id) }

    /** Checks the file on the phone first, so obvious problems never cost a network round trip. */
    suspend fun upload(folderId: String, uri: Uri): Result<MaterialResponse> {
        val file = withContext(Dispatchers.IO) { fileReader.describe(uri) }
            ?: return Result.failure(ApiException("This file could not be read"))

        if (file.mimeType !in ALLOWED_TYPES) {
            return Result.failure(ApiException("Only PDF, JPEG, and PNG files are supported"))
        }
        if (file.sizeBytes > MAX_UPLOAD_BYTES) {
            return Result.failure(ApiException("This file is larger than 10MB"))
        }

        return safeApiCall {
            materialApi.uploadMaterial(
                folderId,
                MultipartBody.Part.createFormData("file", file.name, fileReader.requestBody(file))
            )
        }
    }
}