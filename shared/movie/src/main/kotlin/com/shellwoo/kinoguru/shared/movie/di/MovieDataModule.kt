package com.shellwoo.kinoguru.shared.movie.di

import com.shellwoo.kinoguru.shared.error.ErrorInterceptor
import com.shellwoo.kinoguru.shared.movie.BaseUrls
import com.shellwoo.kinoguru.shared.movie.BuildConfig
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
class MovieDataModule {

    private companion object {
        const val AUTHORIZATION_HEADER = "Authorization"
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
            .baseUrl(BaseUrls.THE_MOVIE_DB_API)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}