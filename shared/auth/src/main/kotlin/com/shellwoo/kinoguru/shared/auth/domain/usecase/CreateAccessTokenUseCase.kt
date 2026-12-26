package com.shellwoo.kinoguru.shared.auth.domain.usecase

import com.shellwoo.kinoguru.shared.auth.domain.repository.AuthRepository
import javax.inject.Inject

class CreateAccessTokenUseCase @Inject constructor(private val authRepository: AuthRepository) :
    suspend (String) -> String by authRepository::createAccessToken
