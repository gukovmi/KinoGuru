package com.shellwoo.kinoguru.feature.movie.search.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.fragment.app.viewModels
import com.shellwoo.kinoguru.core.presentation.observeAsNotNullableState
import com.shellwoo.kinoguru.core.ui.component.BaseFragment
import com.shellwoo.kinoguru.core.ui.component.NO_CONTENT_LAYOUT_ID
import com.shellwoo.kinoguru.core.ui.ext.createComposeView
import com.shellwoo.kinoguru.core.ui.ext.hideKeyboard
import com.shellwoo.kinoguru.feature.movie.search.R
import com.shellwoo.kinoguru.feature.movie.search.SimpleRecognitionListener
import com.shellwoo.kinoguru.feature.movie.search.di.MovieSearchComponentViewModel
import com.shellwoo.kinoguru.feature.movie.search.presentation.MovieSearchViewModel
import com.shellwoo.kinoguru.feature.movie.search.presentation.ScreenState
import com.shellwoo.kinoguru.shared.error.domain.exception.BaseException
import com.shellwoo.kinoguru.shared.error.ui.BaseExceptionMessageConverter
import com.shellwoo.kinoguru.shared.error.ui.showErrorDialog
import com.shellwoo.kinoguru.shared.movie.ui.RatingFormatter
import com.shellwoo.kinoguru.shared.onboarding.ui.OnboardingDialogFragment
import com.shellwoo.kinoguru.shared.onboarding.ui.TargetRect
import com.shellwoo.kinoguru.shared.permission.ui.Permission
import com.shellwoo.kinoguru.shared.permission.ui.checkAndRequestPermission
import com.shellwoo.kinoguru.shared.permission.ui.isPermissionGranted
import java.util.Locale
import javax.inject.Inject

class MovieSearchFragment : BaseFragment(NO_CONTENT_LAYOUT_ID) {

    private companion object {

        const val RECOGNIZER_IMMEDIATELY_SPEECH_PROMPT = "Speak now"
    }

    @Inject
    lateinit var ratingFormatter: RatingFormatter

    @Inject
    lateinit var baseExceptionMessageConverter: BaseExceptionMessageConverter

    private val componentViewModel: MovieSearchComponentViewModel by viewModels()
    private val viewModel: MovieSearchViewModel by viewModels(factoryProducer = ::viewModelFactory)
    private var searchInputBounds: TargetRect = TargetRect.ZERO

    private val speechRecognizer by lazy { SpeechRecognizer.createSpeechRecognizer(requireContext()) }
    private val microPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.handleMicroPermissionResult(it) }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        componentViewModel.component.inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = createComposeView {
        val state by viewModel.state.observeAsNotNullableState()

        MovieSearchScreen(
            state = state,
            ratingFormatter = ratingFormatter::format,
            onQueryChange = viewModel::setQuery,
            onMovieClick = viewModel::selectMovieSuccessItem,
            onMicroPress = ::onMicroPress,
            onMicroRelease = speechRecognizer::stopListening,
            onListDrag = ::hideKeyboard,
            onSearchInputBoundsChange = { searchInputBounds = it },
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initSpeechRecognition()
        observeViewModel()

        if (savedInstanceState == null) {
            viewModel.start()
        }
    }

    private fun initSpeechRecognition() {
        speechRecognizer.setRecognitionListener(
            SimpleRecognitionListener(viewModel::setQuery)
        )
    }

    private fun observeViewModel() {
        viewModel.onboardingEvent.observe(viewLifecycleOwner) { renderOnboarding() }
        viewModel.searchErrorEvent.observe(viewLifecycleOwner, ::renderSearchError)
    }

    private fun onMicroPress() {
        val microAvailable = (viewModel.state.value as? ScreenState.Content)?.microAvailable == true
        if (microAvailable) {
            startListening()
        } else {
            checkAndRequestPermission(
                permission = Permission.MICRO,
                permissionLauncher = microPermissionLauncher,
                onPermissionResult = viewModel::handleMicroPermissionResult,
            )
        }
    }

    private fun startListening() {
        val speechRecognitionIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            .putExtra(RecognizerIntent.EXTRA_PROMPT, RECOGNIZER_IMMEDIATELY_SPEECH_PROMPT)
        speechRecognizer.startListening(speechRecognitionIntent)
    }

    private fun renderOnboarding() {
        OnboardingDialogFragment.show(
            fragmentManager = childFragmentManager,
            targetRect = searchInputBounds,
            description = getString(R.string.movie_search_input_onboarding)
        )
    }

    private fun renderSearchError(baseException: BaseException) {
        showErrorDialog(
            baseExceptionMessageConverter = baseExceptionMessageConverter,
            baseException = baseException,
            retryAction = viewModel::search,
        )
    }

    override fun onResume() {
        super.onResume()
        viewModel.handleMicroPermissionResult(isPermissionGranted(Permission.MICRO))
    }

    override fun onDestroy() {
        speechRecognizer.destroy()
        super.onDestroy()
    }
}