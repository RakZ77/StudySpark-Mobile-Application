package kh.edu.rupp.studyspark.core.network

import kh.edu.rupp.studyspark.core.storage.SessionStore
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/** Adds "Authorization: Bearer <token>" to every request sent through the authenticated client. */
class AuthInterceptor @Inject constructor(
    private val sessionStore: SessionStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionStore.currentSession()?.accessToken
        val request = if (token != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}