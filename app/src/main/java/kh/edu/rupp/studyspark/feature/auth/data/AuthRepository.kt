package kh.edu.rupp.studyspark.feature.auth.data

import kh.edu.rupp.studyspark.core.network.safeApiCall
import kh.edu.rupp.studyspark.core.storage.Session
import kh.edu.rupp.studyspark.core.storage.SessionStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val sessionStore: SessionStore
) {

    suspend fun login(email: String, password: String, rememberMe: Boolean): Result<Unit> =
        safeApiCall {
            val response = authApi.login(LoginRequest(email.trim().lowercase(), password))
            sessionStore.save(response.toSession(rememberMe))
        }

    /** Creates the account, then signs in with it straight away. */
    suspend fun register(name: String, email: String, password: String): Result<Unit> =
        safeApiCall {
            val cleanEmail = email.trim().lowercase()
            authApi.register(RegisterRequest(cleanEmail, password, name.trim().ifEmpty { null }))
            val response = authApi.login(LoginRequest(cleanEmail, password))
            sessionStore.save(response.toSession(persist = true))
        }

    suspend fun logout() {
        sessionStore.currentSession()?.let { session ->
            // Best effort: even if the server cannot be reached, the user must still be signed out locally.
            runCatching { authApi.logout(RefreshRequest(session.refreshToken)) }
        }
        sessionStore.clear()
    }

    private fun AuthResponse.toSession(persist: Boolean) = Session(
        accessToken = accessToken,
        refreshToken = refreshToken,
        displayName = user.fullName?.takeIf { it.isNotBlank() } ?: user.email.substringBefore('@'),
        persist = persist
    )
}