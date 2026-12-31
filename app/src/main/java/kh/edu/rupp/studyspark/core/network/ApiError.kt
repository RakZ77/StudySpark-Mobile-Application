package kh.edu.rupp.studyspark.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import retrofit2.HttpException
import java.io.IOException

/** The error format every backend endpoint uses. */
@Serializable
data class ErrorResponse(
    val status: Int = 0,
    val error: String = "",
    val message: String = "",
    val fieldErrors: Map<String, String>? = null
)

/** An error whose [message] is already safe and friendly to show to the user. */
class ApiException(
    message: String,
    val status: Int = 0
) : Exception(message)

/** Runs a network call and turns every failure into an [ApiException] inside a [Result]. */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(e.toApiException())
    } catch (e: IOException) {
        Result.failure(ApiException("Can't reach the server. Check your connection and try again."))
    }

private fun HttpException.toApiException(): ApiException {
    val body = try {
        response()?.errorBody()?.string()?.let { apiJson.decodeFromString<ErrorResponse>(it) }
    }catch (e: Exception){
        null
    }

    // For validation errors, show the first field message; otherwise the general message.
    val text = body?.fieldErrors?.values?.firstOrNull()
        ?: body?.message?.takeIf { it.isNotBlank() }
        ?: "Something went wrong (error ${code()})."

    return ApiException(text, code())
}
