package com.shellwoo.kinoguru.shared.account.data.repository

import com.shellwoo.kinoguru.shared.account.data.converter.AccountModelConverter
import com.shellwoo.kinoguru.shared.account.data.network.AccountApi
import com.shellwoo.kinoguru.shared.account.domain.entity.Account
import com.shellwoo.kinoguru.shared.account.domain.repository.AccountRepository
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val accountApi: AccountApi,
    private val accountModelConverter: AccountModelConverter,
) : AccountRepository {

    override suspend fun get(sessionId: String): Account =
        accountModelConverter.toEntity(accountApi.get(sessionId))
}
