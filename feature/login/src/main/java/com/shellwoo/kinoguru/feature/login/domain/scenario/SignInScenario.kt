package com.shellwoo.kinoguru.feature.login.domain.scenario

import com.shellwoo.kinoguru.shared.auth.domain.usecase.CreateAccessTokenUseCase
import com.shellwoo.kinoguru.shared.session.domain.usecase.CreateSessionUseCase
import com.shellwoo.kinoguru.shared.session.domain.usecase.SaveSessionIdUseCase
import javax.inject.Inject

class SignInScenario @Inject constructor(
    private val createAccessTokenUseCase: CreateAccessTokenUseCase,
    private val createSessionUseCase: CreateSessionUseCase,
    private val saveSessionIdUseCase: SaveSessionIdUseCase,
) {

    suspend operator fun invoke(requestToken: String) {
        val accessToken = createAccessTokenUseCase(requestToken)
        val sessionId = createSessionUseCase(accessToken)

        saveSessionIdUseCase(sessionId)
    }
}
