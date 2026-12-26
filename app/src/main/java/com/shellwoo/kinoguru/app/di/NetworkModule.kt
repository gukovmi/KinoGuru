package com.shellwoo.kinoguru.app.di

import com.shellwoo.kinoguru.app.BuildConfig
import com.shellwoo.kinoguru.shared.error.ErrorInterceptor
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
class NetworkModule {

    private companion object {
        const val AUTHORIZATION_HEADER = "Authorization"
        const val THE_MOVIE_DB_API_URL = "https://api.themoviedb.org/3/"
    }

    @Provides
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            setLevel(HttpLoggingInterceptor.Level.BODY)
            redactHeader(AUTHORIZATION_HEADER)
        }

    @Provides
    fun provideTheMovieDbOkHttpClient(
        httpLoggingInterceptor: HttpLoggingInterceptor,
        errorInterceptor: ErrorInterceptor,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header(AUTHORIZATION_HEADER, "Bearer ${BuildConfig.THE_MOVIE_DB_READ_ACCESS_TOKEN}")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(httpLoggingInterceptor)
            .addInterceptor(errorInterceptor)
            .build()

    @Provides
    fun provideTheMovieDbRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(THE_MOVIE_DB_API_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
