package com.shellwoo.kinoguru.shared.account.di

import com.shellwoo.kinoguru.shared.account.data.network.AccountApi
import com.shellwoo.kinoguru.shared.account.data.repository.AccountRepositoryImpl
import com.shellwoo.kinoguru.shared.account.domain.repository.AccountRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import retrofit2.Retrofit

@Module
abstract class AccountDataModule {

    companion object {

        @Provides
        fun provideAccountApi(retrofit: Retrofit): AccountApi =
            retrofit.create(AccountApi::class.java)
    }

    @Binds
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository
}
