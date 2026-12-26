package com.shellwoo.kinoguru.feature.login.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shellwoo.kinoguru.core.coroutines.launchTrying
import com.shellwoo.kinoguru.core.presentation.SingleLiveEvent
import com.shellwoo.kinoguru.feature.login.domain.scenario.SignInScenario
import com.shellwoo.kinoguru.shared.auth.domain.usecase.CreateRequestTokenUseCase
import com.shellwoo.kinoguru.shared.error.domain.exception.BaseException
import com.shellwoo.kinoguru.shared.error.domain.usecase.GetBaseExceptionUseCase
import javax.inject.Inject

class LoginViewModel @Inject constructor(
    private val createRequestTokenUseCase: CreateRequestTokenUseCase,
    private val signInScenario: SignInScenario,
    private val getBaseExceptionUseCase: GetBaseExceptionUseCase,
    private val router: LoginRouter,
) : ViewModel() {

    private companion object {
        const val REDIRECT = "kinoguru://auth"
    }

    private val _state = MutableLiveData<LoginState>(LoginState.Initial)
    val state: LiveData<LoginState> = _state

    private val _signInErrorEvent = SingleLiveEvent<BaseException>()
    val signInErrorEvent: LiveData<BaseException> = _signInErrorEvent

    fun createRequestToken() {
        viewModelScope.launchTrying(
            errorHandler = ::handleRequestTokenError,
            block = {
                _state.value = LoginState.RequestTokenLoading

                val requestToken = createRequestTokenUseCase(REDIRECT)

                _state.value = LoginState.Approval(requestToken)
            },
        )
    }

    private fun handleRequestTokenError(exception: Exception) {
        _state.value = LoginState.RequestTokenError
        _signInErrorEvent(getBaseExceptionUseCase(exception))
    }

    fun signIn() {
        val requestToken = getApprovedRequestToken() ?: return

        viewModelScope.launchTrying(
            errorHandler = { exception -> handleSessionError(exception, requestToken) },
            block = {
                _state.value = LoginState.SessionLoading

                signInScenario(requestToken)

                router.openMainScreen()
            },
        )
    }

    private fun getApprovedRequestToken(): String? =
        when (val state = _state.value) {
            is LoginState.Approval -> state.requestToken
            is LoginState.SessionError -> state.requestToken
            else -> null
        }

    private fun handleSessionError(exception: Exception, requestToken: String) {
        _state.value = LoginState.SessionError(requestToken)
        _signInErrorEvent(getBaseExceptionUseCase(exception))
    }

    fun retry() {
        when (_state.value) {
            LoginState.RequestTokenError -> createRequestToken()
            is LoginState.SessionError -> signIn()
            else -> Unit
        }
    }
}
