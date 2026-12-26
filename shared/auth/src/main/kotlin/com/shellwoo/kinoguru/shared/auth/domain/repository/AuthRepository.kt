package com.shellwoo.kinoguru.shared.auth.domain.repository

interface AuthRepository {

    suspend fun createRequestToken(redirectTo: String): String

    suspend fun createAccessToken(requestToken: String): String
}
