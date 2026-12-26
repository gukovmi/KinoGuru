package com.shellwoo.kinoguru.shared.session.domain.usecase

import com.shellwoo.kinoguru.shared.session.domain.repository.SessionRepository
import javax.inject.Inject

class CreateSessionUseCase @Inject constructor(private val sessionRepository: SessionRepository) :
    suspend (String) -> String by sessionRepository::create
