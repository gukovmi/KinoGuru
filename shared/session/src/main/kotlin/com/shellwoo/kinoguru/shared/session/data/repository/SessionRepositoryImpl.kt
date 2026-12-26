package com.shellwoo.kinoguru.shared.session.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.shellwoo.kinoguru.shared.session.data.network.SessionApi
import com.shellwoo.kinoguru.shared.session.data.network.model.CreateSessionRequestModel
import com.shellwoo.kinoguru.shared.session.di.SessionDataStoreQualifier
import com.shellwoo.kinoguru.shared.session.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val sessionApi: SessionApi,
    @SessionDataStoreQualifier private val dataStore: DataStore<Preferences>,
) : SessionRepository {

    private companion object {

        const val SESSION_ID = "SESSION_ID"
    }

    override suspend fun create(accessToken: String): String =
        sessionApi.create(CreateSessionRequestModel(accessToken)).sessionId

    override suspend fun get(): String? =
        dataStore.data.map {
            it[stringPreferencesKey(SESSION_ID)]
        }.first()

    override suspend fun save(sessionId: String) {
        dataStore.edit {
            it[stringPreferencesKey(SESSION_ID)] = sessionId
        }
    }
}
