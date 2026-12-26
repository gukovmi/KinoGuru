package com.shellwoo.kinoguru.feature.login.presentation

sealed interface LoginState {

    object Initial : LoginState

    object RequestTokenLoading : LoginState

    data class Approval(
        val requestToken: String,
    ) : LoginState

    object RequestTokenError : LoginState

    object SessionLoading : LoginState

    data class SessionError(
        val requestToken: String,
    ) : LoginState
}
