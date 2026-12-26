package com.shellwoo.kinoguru.shared.account.domain.usecase

import com.shellwoo.kinoguru.shared.account.domain.entity.Account
import com.shellwoo.kinoguru.shared.account.domain.repository.AccountRepository
import javax.inject.Inject

class GetAccountUseCase @Inject constructor(private val accountRepository: AccountRepository) :
    suspend (String) -> Account by accountRepository::get
