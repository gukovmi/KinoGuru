package com.shellwoo.kinoguru.shared.auth.data.network

import com.shellwoo.kinoguru.shared.auth.data.network.model.AccessTokenModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateAccessTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.CreateRequestTokenRequestModel
import com.shellwoo.kinoguru.shared.auth.data.network.model.RequestTokenModel
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("4/auth/request_token")
    suspend fun createRequestToken(@Body request: CreateRequestTokenRequestModel): RequestTokenModel

    @POST("4/auth/access_token")
    suspend fun createAccessToken(@Body request: CreateAccessTokenRequestModel): AccessTokenModel
}
