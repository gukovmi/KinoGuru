package com.shellwoo.kinoguru.shared.session.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.shellwoo.kinoguru.shared.session.data.network.SessionApi
import com.shellwoo.kinoguru.shared.session.data.network.model.CreateSessionRequestModel
import com.shellwoo.kinoguru.shared.session.data.network.model.SessionModel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
internal class SessionRepositoryImplTest {

    private val api: SessionApi = mock()

    private val dataStore: DataStore<Preferences> = mock()

    private val repository = SessionRepositoryImpl(api, dataStore)

    @Test
    fun `create EXPECT session id`() = runTest {
        val accessToken = "access_token"
        val expected = "session_id"
        whenever(api.create(CreateSessionRequestModel(accessToken))).thenReturn(SessionModel(expected))

        val actual = repository.create(accessToken)

        assertEquals(expected, actual)
    }

    @Test
    fun `get, data store has session id EXPECT session id`() = runTest {
        val expected = "session_id"
        val preferences: Preferences = mock()
        whenever(dataStore.data).thenReturn(flowOf(preferences))
        whenever(preferences[stringPreferencesKey("SESSION_ID")]).thenReturn(expected)

        val actual = repository.get()

        assertEquals(expected, actual)
    }

    @Test
    fun `get, data store does not have session id EXPECT null`() = runTest {
        val preferences: Preferences = mock()
        whenever(dataStore.data).thenReturn(flowOf(preferences))
        whenever(preferences[stringPreferencesKey("SESSION_ID")]).thenReturn(null)

        val actual = repository.get()

        assertNull(actual)
    }

    @Test
    fun `save EXPECT data store edit`() = runTest {
        repository.save("session_id")

        verify(dataStore).edit(any())
    }
}
