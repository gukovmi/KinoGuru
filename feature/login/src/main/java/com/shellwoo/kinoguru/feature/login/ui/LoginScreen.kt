package com.shellwoo.kinoguru.feature.login.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.shellwoo.kinoguru.feature.login.R
import com.shellwoo.kinoguru.feature.login.presentation.LoginState

@Composable
fun LoginScreen(
    state: LoginState,
    onSignInClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (state) {
            LoginState.Initial, LoginState.RequestTokenError, is LoginState.Approval, is LoginState.SessionError -> Button(
                modifier = Modifier.align(Alignment.Center),
                onClick = onSignInClick,
            ) {
                Text(text = stringResource(R.string.login_tmdb_button))
            }

            LoginState.RequestTokenLoading, LoginState.SessionLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Preview
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        state = LoginState.Initial,
        onSignInClick = {},
    )
}
