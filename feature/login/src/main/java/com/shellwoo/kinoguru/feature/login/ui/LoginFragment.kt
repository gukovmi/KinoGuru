package com.shellwoo.kinoguru.feature.login.ui

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.browser.auth.AuthTabIntent
import androidx.compose.runtime.getValue
import androidx.fragment.app.viewModels
import com.shellwoo.kinoguru.core.presentation.observeAsNotNullableState
import com.shellwoo.kinoguru.core.ui.component.BaseFragment
import com.shellwoo.kinoguru.core.ui.component.NO_CONTENT_LAYOUT_ID
import com.shellwoo.kinoguru.core.ui.ext.createComposeView
import com.shellwoo.kinoguru.feature.login.di.LoginComponentViewModel
import com.shellwoo.kinoguru.feature.login.presentation.LoginState
import com.shellwoo.kinoguru.feature.login.presentation.LoginViewModel
import com.shellwoo.kinoguru.shared.error.domain.exception.BaseException
import com.shellwoo.kinoguru.shared.error.ui.BaseExceptionMessageConverter
import com.shellwoo.kinoguru.shared.error.ui.showErrorDialog
import javax.inject.Inject

class LoginFragment : BaseFragment(NO_CONTENT_LAYOUT_ID) {

    private companion object {
        const val APPROVE_URL = "https://www.themoviedb.org/auth/access?request_token="
        const val REDIRECT_SCHEME = "kinoguru"
    }

    private val componentViewModel: LoginComponentViewModel by viewModels()

    private val viewModel: LoginViewModel by viewModels(factoryProducer = ::viewModelFactory)

    private val authTabLauncher = AuthTabIntent.registerActivityResultLauncher(this, ::handleAuthResult)

    @Inject
    lateinit var baseExceptionMessageConverter: BaseExceptionMessageConverter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        componentViewModel.component.inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        createComposeView {
            val state by viewModel.state.observeAsNotNullableState()

            LoginScreen(
                state = state,
                onSignInClick = viewModel::createRequestToken,
            )
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.state.observe(viewLifecycleOwner) { state ->
            if (state is LoginState.Approval) {
                openApprovePage(state.requestToken)
            }
        }
        viewModel.signInErrorEvent.observe(viewLifecycleOwner, ::renderSignInError)
    }

    private fun handleAuthResult(result: AuthTabIntent.AuthResult) {
        if (result.resultCode != AuthTabIntent.RESULT_OK) return

        viewModel.signIn()
    }

    private fun openApprovePage(requestToken: String) {
        val url = Uri.parse(APPROVE_URL + requestToken)

        AuthTabIntent.Builder().build().launch(authTabLauncher, url, REDIRECT_SCHEME)
    }

    private fun renderSignInError(baseException: BaseException) {
        showErrorDialog(
            baseException = baseException,
            baseExceptionMessageConverter = baseExceptionMessageConverter,
            retryAction = viewModel::retry,
        )
    }
}
