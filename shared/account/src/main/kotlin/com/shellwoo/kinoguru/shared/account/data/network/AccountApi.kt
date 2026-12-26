package com.shellwoo.kinoguru.shared.account.data.network

import com.shellwoo.kinoguru.shared.account.data.network.model.AccountModel
import retrofit2.http.GET
import retrofit2.http.Query

interface AccountApi {

    @GET("3/account")
    suspend fun get(@Query("session_id") sessionId: String): AccountModel
}
