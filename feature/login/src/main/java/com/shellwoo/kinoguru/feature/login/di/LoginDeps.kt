package com.shellwoo.kinoguru.feature.login.di

import com.shellwoo.kinoguru.feature.login.presentation.LoginRouter
import com.shellwoo.kinoguru.shared.auth.domain.usecase.CreateAccessTokenUseCase
import com.shellwoo.kinoguru.shared.auth.domain.usecase.CreateRequestTokenUseCase
import com.shellwoo.kinoguru.shared.error.domain.usecase.GetBaseExceptionUseCase
import com.shellwoo.kinoguru.shared.error.ui.BaseExceptionMessageConverter
import com.shellwoo.kinoguru.shared.session.domain.usecase.CreateSessionUseCase
import com.shellwoo.kinoguru.shared.session.domain.usecase.SaveSessionIdUseCase

interface LoginDeps {

    val createRequestTokenUseCase: CreateRequestTokenUseCase
    val createAccessTokenUseCase: CreateAccessTokenUseCase
    val createSessionUseCase: CreateSessionUseCase
    val saveSessionIdUseCase: SaveSessionIdUseCase
    val getBaseExceptionUseCase: GetBaseExceptionUseCase
    val baseExceptionMessageConverter: BaseExceptionMessageConverter
    val loginRouter: LoginRouter
}
