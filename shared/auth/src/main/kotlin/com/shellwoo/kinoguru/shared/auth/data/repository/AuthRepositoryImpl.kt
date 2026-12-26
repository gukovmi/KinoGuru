package com.shellwoo.kinoguru.shared.auth.data.repository

import com.shellwoo.kinoguru.shared.auth.data.network.AuthApi
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateAccessTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateRequestTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
) : AuthRepository {

    override suspend fun createRequestToken(redirectTo: String): String =
        authApi.createRequestToken(CreateRequestTokenRequestModel(redirectTo)).requestToken

    override suspend fun createAccessToken(requestToken: String): String =
        authApi.createAccessToken(CreateAccessTokenRequestModel(requestToken)).accessToken
}
