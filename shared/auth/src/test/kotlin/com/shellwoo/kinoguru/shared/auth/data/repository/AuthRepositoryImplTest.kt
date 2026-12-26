package com.shellwoo.kinoguru.shared.auth.data.repository

import com.shellwoo.kinoguru.shared.auth.data.network.AuthApi
import com.shellwoo.kinoguru.shared.auth.data.network.model.AccessTokenModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateAccessTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateRequestTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.RequestTokenModel
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class AuthRepositoryImplTest {

    private val api: AuthApi = mock()

    private val repository = AuthRepositoryImpl(api)

    @Test
    fun `create request token EXPECT request token`() = runTest {
        val redirectTo = "kinoguru://auth"
        val requestToken = "request_token"
        whenever(api.createRequestToken(CreateRequestTokenRequestModel(redirectTo))).thenReturn(RequestTokenModel(requestToken))

        val actual = repository.createRequestToken(redirectTo)

        assertEquals(requestToken, actual)
    }

    @Test
    fun `create access token EXPECT access token`() = runTest {
        val requestToken = "request_token"
        val accessToken = "access_token"
        whenever(api.createAccessToken(CreateAccessTokenRequestModel(requestToken))).thenReturn(AccessTokenModel(accessToken))

        val actual = repository.createAccessToken(requestToken)

        assertEquals(accessToken, actual)
    }

    @Test
    fun `create access token EXPECT api called with request token`() = runTest {
        val requestToken = "request_token"
        whenever(api.createAccessToken(CreateAccessTokenRequestModel(requestToken))).thenReturn(AccessTokenModel("access_token"))

        repository.createAccessToken(requestToken)

        verify(api).createAccessToken(CreateAccessTokenRequestModel(requestToken))
    }
}
