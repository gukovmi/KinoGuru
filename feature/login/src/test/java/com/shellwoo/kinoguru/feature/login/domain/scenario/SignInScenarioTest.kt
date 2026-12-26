package com.shellwoo.kinoguru.feature.login.domain.scenario

import com.shellwoo.kinoguru.shared.auth.domain.usecase.CreateAccessTokenUseCase
import com.shellwoo.kinoguru.shared.session.domain.usecase.CreateSessionUseCase
import com.shellwoo.kinoguru.shared.session.domain.usecase.SaveSessionIdUseCase
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class SignInScenarioTest {

    private val createAccessTokenUseCase: CreateAccessTokenUseCase = mock()
    private val createSessionUseCase: CreateSessionUseCase = mock()
    private val saveSessionIdUseCase: SaveSessionIdUseCase = mock()

    private val scenario = SignInScenario(createAccessTokenUseCase, createSessionUseCase, saveSessionIdUseCase)

    private val requestToken: String = "request_token"
    private val accessToken: String = "access_token"
    private val sessionId: String = "session_id"

    @Test
    fun `invoke EXPECT session id saved`() = runTest {
        whenever(createAccessTokenUseCase(requestToken)).thenReturn(accessToken)
        whenever(createSessionUseCase(accessToken)).thenReturn(sessionId)

        scenario(requestToken)

        verify(saveSessionIdUseCase)(sessionId)
    }

    @Test
    fun `invoke, access token is not created EXPECT exception is propagated`() = runTest {
        val error: RuntimeException = RuntimeException()
        whenever(createAccessTokenUseCase(requestToken)).thenThrow(error)

        val actual = assertThrows<RuntimeException> { scenario(requestToken) }

        assertEquals(error, actual)
    }
}
