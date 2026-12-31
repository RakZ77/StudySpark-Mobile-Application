package kh.edu.rupp.studyspark.core.network

import kh.edu.rupp.studyspark.core.storage.SessionStore
import kh.edu.rupp.studyspark.feature.auth.data.AuthApi
import kh.edu.rupp.studyspark.feature.auth.data.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class TokenAuthenticator @Inject constructor(
    private val sessionStore: SessionStore,
    private val authApi: AuthApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // This request was already retried once with a new token: give up instead of looping.
        if (response.priorResponse != null) return null

        val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ") ?: return null

        // Only one refresh at a time; other 401s wait here and then reuse the new token.
        return synchronized(lock) {
            val current = sessionStore.currentSession() ?: return@synchronized null

            if (current.accessToken != failedToken) {
                // Another request has already refreshed the tokens.
                return@synchronized response.request.withToken(current.accessToken)
            }

            try {
                val refreshed = runBlocking { authApi.refresh(RefreshRequest(current.refreshToken)) }
                runBlocking {
                    sessionStore.save(
                        current.copy(accessToken = refreshed.accessToken, refreshToken = refreshed.refreshToken)
                    )
                }
                response.request.withToken(refreshed.accessToken)
            } catch (e: HttpException) {
                // The refresh token itself was rejected, so the session is over: back to the login screen.
                if (e.code() == 401) runBlocking { sessionStore.clear() }
                null
            } catch (e: IOException) {
                null
            }
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}