package com.shellwoo.kinoguru.shared.session.data.network

import com.shellwoo.kinoguru.shared.session.data.network.model.CreateSessionRequestModel
import com.shellwoo.kinoguru.shared.session.data.network.model.SessionModel
import retrofit2.http.Body
import retrofit2.http.POST

interface SessionApi {

    @POST("3/authentication/session/convert/4")
    suspend fun create(@Body request: CreateSessionRequestModel): SessionModel
}
