package kh.edu.rupp.studyspark.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kh.edu.rupp.studyspark.BuildConfig
import kh.edu.rupp.studyspark.core.network.AuthInterceptor
import kh.edu.rupp.studyspark.core.network.TokenAuthenticator
import kh.edu.rupp.studyspark.core.network.apiJson
import kh.edu.rupp.studyspark.feature.auth.data.AuthApi
import kh.edu.rupp.studyspark.feature.folder.data.FolderApi
import kh.edu.rupp.studyspark.feature.material.data.MaterialApi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private fun buildRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(apiJson.asConverterFactory("application/json".toMediaType()))
            .build()

    /** A plain client with no token handling. Used for the auth endpoints themselves. */
    @Provides
    @Singleton
    @Named("bare")
    fun provideBareOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    // BASIC logs only the request line and status; BODY would print passwords into Logcat.
                    level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
                    else HttpLoggingInterceptor.Level.NONE
                    redactHeader("Authorization")
                }
            )
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS) // AI requests on the backend can take a while
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(@Named("bare") client: OkHttpClient): AuthApi =
        buildRetrofit(client).create(AuthApi::class.java)

    /** The client every other feature uses: adds the token, and refreshes it when it expires. */
    @Provides
    @Singleton
    @Named("authed")
    fun provideAuthedOkHttpClient(
        @Named("bare") bare: OkHttpClient,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient =
        bare.newBuilder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()

    /** Features such as folders will build their API interfaces from this one. */
    @Provides
    @Singleton
    @Named("authed")
    fun provideAuthedRetrofit(@Named("authed") client: OkHttpClient): Retrofit =
        buildRetrofit(client)

    @Provides
    @Singleton
    fun provideFolderApi(@Named("authed") retrofit: Retrofit): FolderApi =
        retrofit.create(FolderApi::class.java)

    @Provides
    @Singleton
    fun provideMaterialApi(@Named("authed") retrofit: Retrofit): MaterialApi =
        retrofit.create(MaterialApi::class.java)
}