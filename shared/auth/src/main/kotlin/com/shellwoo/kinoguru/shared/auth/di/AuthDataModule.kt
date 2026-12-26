package com.shellwoo.kinoguru.shared.auth.di

import com.shellwoo.kinoguru.shared.auth.data.network.AuthApi
import com.shellwoo.kinoguru.shared.auth.data.repository.AuthRepositoryImpl
import com.shellwoo.kinoguru.shared.auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import retrofit2.Retrofit

@Module
abstract class AuthDataModule {

    companion object {

        @Provides
        fun provideAuthApi(retrofit: Retrofit): AuthApi =
            retrofit.create(AuthApi::class.java)
    }

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
