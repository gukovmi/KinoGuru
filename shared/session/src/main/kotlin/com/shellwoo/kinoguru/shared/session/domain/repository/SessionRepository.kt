package com.shellwoo.kinoguru.shared.session.domain.repository

interface SessionRepository {

    suspend fun create(accessToken: String): String

    suspend fun get(): String?

    suspend fun save(sessionId: String)
}
