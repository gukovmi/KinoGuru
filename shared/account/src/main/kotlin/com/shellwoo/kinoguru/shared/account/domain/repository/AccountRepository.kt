package com.shellwoo.kinoguru.shared.account.domain.repository

import com.shellwoo.kinoguru.shared.account.domain.entity.Account

interface AccountRepository {

    suspend fun get(sessionId: String): Account
}
