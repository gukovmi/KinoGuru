package com.shellwoo.kinoguru.shared.account.data.repository

import com.shellwoo.kinoguru.shared.account.data.converter.AccountModelConverter
import com.shellwoo.kinoguru.shared.account.data.network.AccountApi
import com.shellwoo.kinoguru.shared.account.data.network.model.AccountModel
import com.shellwoo.kinoguru.shared.account.domain.entity.Account
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
internal class AccountRepositoryImplTest {

    private val api: AccountApi = mock()

    private val accountModelConverter: AccountModelConverter = mock()

    private val repository = AccountRepositoryImpl(api, accountModelConverter)

    @Test
    fun `get EXPECT account`() = runTest {
        val sessionId = "session_id"
        val accountModel: AccountModel = mock()
        val expected: Account = mock()
        whenever(api.get(sessionId)).thenReturn(accountModel)
        whenever(accountModelConverter.toEntity(accountModel)).thenReturn(expected)

        val actual = repository.get(sessionId)

        assertEquals(expected, actual)
    }
}
