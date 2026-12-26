package com.shellwoo.kinoguru.shared.session.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.shellwoo.kinoguru.shared.session.data.datastore.sessionDataStore
import com.shellwoo.kinoguru.shared.session.data.network.SessionApi
import com.shellwoo.kinoguru.shared.session.data.repository.SessionRepositoryImpl
import com.shellwoo.kinoguru.shared.session.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import retrofit2.Retrofit

@Module
abstract class SessionDataModule {

    companion object {

        @Provides
        @SessionDataStoreQualifier
        fun provideSessionDataStore(context: Context): DataStore<Preferences> =
            context.sessionDataStore

        @Provides
        fun provideSessionApi(retrofit: Retrofit): SessionApi =
            retrofit.create(SessionApi::class.java)
    }

    @Binds
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository
}
