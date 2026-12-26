package com.shellwoo.kinoguru.feature.login.presentation

import androidx.lifecycle.Observer
import com.shellwoo.kinoguru.core.test.unit.InstantTaskExecutorExtension
import com.shellwoo.kinoguru.core.test.unit.TestCoroutineExtension
import com.shellwoo.kinoguru.feature.login.domain.scenario.SignInScenario
import com.shellwoo.kinoguru.shared.auth.domain.usecase.CreateRequestTokenUseCase
import com.shellwoo.kinoguru.shared.error.domain.exception.BaseException
import com.shellwoo.kinoguru.shared.error.domain.exception.ConnectException
import com.shellwoo.kinoguru.shared.error.domain.usecase.GetBaseExceptionUseCase
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InOrder
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class, InstantTaskExecutorExtension::class, TestCoroutineExtension::class)
class LoginViewModelTest {

    private val createRequestTokenUseCase: CreateRequestTokenUseCase = mock()
    private val signInScenario: SignInScenario = mock()
    private val getBaseExceptionUseCase: GetBaseExceptionUseCase = mock()
    private val router: LoginRouter = mock()

    private val viewModel = LoginViewModel(createRequestTokenUseCase, signInScenario, getBaseExceptionUseCase, router)

    private val stateObserver: Observer<LoginState> = mock()
    private val signInErrorEventObserver: Observer<BaseException> = mock()

    private val redirectTo: String = "kinoguru://auth"
    private val requestToken: String = "request_token"
    private val error: RuntimeException = RuntimeException()
    private val baseException: BaseException = ConnectException.ClientConnectException

    @Test
    fun `create request token EXPECT request token loading then approval state`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        viewModel.state.observeForever(stateObserver)

        viewModel.createRequestToken()

        val inOrder: InOrder = inOrder(stateObserver)
        inOrder.verify(stateObserver).onChanged(LoginState.RequestTokenLoading)
        inOrder.verify(stateObserver).onChanged(LoginState.Approval(requestToken))
    }

    @Test
    fun `create request token, error EXPECT request token error state`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenThrow(error)
        whenever(getBaseExceptionUseCase(error)).thenReturn(baseException)
        viewModel.state.observeForever(stateObserver)

        viewModel.createRequestToken()

        verify(stateObserver).onChanged(LoginState.RequestTokenError)
    }

    @Test
    fun `create request token, error EXPECT sign in error event`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenThrow(error)
        whenever(getBaseExceptionUseCase(error)).thenReturn(baseException)
        viewModel.signInErrorEvent.observeForever(signInErrorEventObserver)

        viewModel.createRequestToken()

        verify(signInErrorEventObserver).onChanged(baseException)
    }

    @Test
    fun `sign in, request token is approved EXPECT session loading state`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        viewModel.createRequestToken()
        viewModel.state.observeForever(stateObserver)

        viewModel.signIn()

        verify(stateObserver).onChanged(LoginState.SessionLoading)
    }

    @Test
    fun `sign in, request token is approved EXPECT sign in scenario called with request token`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        viewModel.createRequestToken()

        viewModel.signIn()

        verify(signInScenario)(requestToken)
    }

    @Test
    fun `sign in, request token is approved EXPECT main screen opened`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        viewModel.createRequestToken()

        viewModel.signIn()

        verify(router).openMainScreen()
    }

    @Test
    fun `sign in, error EXPECT session error state`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        whenever(signInScenario(requestToken)).thenThrow(error)
        whenever(getBaseExceptionUseCase(error)).thenReturn(baseException)
        viewModel.createRequestToken()
        viewModel.state.observeForever(stateObserver)

        viewModel.signIn()

        verify(stateObserver).onChanged(LoginState.SessionError(requestToken))
    }

    @Test
    fun `sign in, error EXPECT sign in error event`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        whenever(signInScenario(requestToken)).thenThrow(error)
        whenever(getBaseExceptionUseCase(error)).thenReturn(baseException)
        viewModel.createRequestToken()
        viewModel.signInErrorEvent.observeForever(signInErrorEventObserver)

        viewModel.signIn()

        verify(signInErrorEventObserver).onChanged(baseException)
    }

    @Test
    fun `retry, request token error EXPECT approval state`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenThrow(error).thenReturn(requestToken)
        whenever(getBaseExceptionUseCase(error)).thenReturn(baseException)
        viewModel.createRequestToken()
        viewModel.state.observeForever(stateObserver)

        viewModel.retry()

        verify(stateObserver).onChanged(LoginState.Approval(requestToken))
    }

    @Test
    fun `retry, session error EXPECT sign in scenario called twice with same request token`() = runTest {
        whenever(createRequestTokenUseCase(redirectTo)).thenReturn(requestToken)
        whenever(signInScenario(requestToken)).thenThrow(error).thenReturn(Unit)
        whenever(getBaseExceptionUseCase(error)).thenReturn(baseException)
        viewModel.createRequestToken()
        viewModel.signIn()

        viewModel.retry()

        verify(signInScenario, times(2))(requestToken)
    }
}
