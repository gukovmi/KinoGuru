package com.shellwoo.kinoguru.shared.auth.data.repository

import com.shellwoo.kinoguru.shared.auth.data.network.AuthApi
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateAccessTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateRequestTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
) : AuthRepository {

    private companion object {
        const val REDIRECT_TO = "kinoguru://auth"
    }

    override suspend fun createRequestToken(): String =
        authApi.createRequestToken(CreateRequestTokenRequestModel(REDIRECT_TO)).requestToken

    override suspend fun createAccessToken(requestToken: String): String =
        authApi.createAccessToken(CreateAccessTokenRequestModel(requestToken)).accessToken
}
