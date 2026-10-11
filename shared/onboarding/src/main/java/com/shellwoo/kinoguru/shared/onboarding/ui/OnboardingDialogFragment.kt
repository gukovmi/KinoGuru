package com.shellwoo.kinoguru.shared.onboarding.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.shellwoo.kinoguru.design.resource.AppTheme
import com.shellwoo.kinoguru.design.resource.R as designResourceR

const val DESCRIPTION_KEY = "DESCRIPTION_KEY"
const val TARGET_RECT_KEY = "TARGET_RECT_KEY"
private var Bundle.description: String
    get() = getString(DESCRIPTION_KEY) ?: ""
    set(value) = putString(DESCRIPTION_KEY, value)

private var Bundle.targetRect: TargetRect
    get() = getSerializable(TARGET_RECT_KEY) as TargetRect
    set(value) = putSerializable(TARGET_RECT_KEY, value)

class OnboardingDialogFragment : DialogFragment() {

    companion object {

        private const val ONBOARDING_DIALOG_TAG = "ONBOARDING_DIALOG_TAG"

        fun show(fragmentManager: FragmentManager, targetRect: TargetRect, description: String) {
            fragmentManager.beginTransaction()
                .add(newInstance(description, targetRect), ONBOARDING_DIALOG_TAG)
                .commit()
        }

        private fun newInstance(description: String, targetRect: TargetRect): OnboardingDialogFragment =
            OnboardingDialogFragment().apply {
                arguments = Bundle().apply {
                    this.description = description
                    this.targetRect = targetRect
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, designResourceR.style.Dialog_Colored_Full_Transparent)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            AppTheme {
                Onboarding(
                    targetRect = requireNotNull(arguments?.targetRect),
                    description = requireNotNull(arguments?.description),
                    onOkClick = ::dismiss,
                )
            }
        }
    }
}