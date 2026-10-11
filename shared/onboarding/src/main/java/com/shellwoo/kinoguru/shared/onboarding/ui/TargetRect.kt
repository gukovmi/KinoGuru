package com.shellwoo.kinoguru.shared.onboarding.ui

import androidx.compose.ui.geometry.Rect
import java.io.Serializable

data class TargetRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) : Serializable {

    companion object {

        val ZERO = TargetRect(
            left = 0f,
            top = 0f,
            right = 0f,
            bottom = 0f,
        )

        fun toRect(targetRect: TargetRect): Rect =
            Rect(
                left = targetRect.left,
                top = targetRect.top,
                right = targetRect.right,
                bottom = targetRect.bottom,
            )

        fun fromRect(rect: Rect): TargetRect =
            TargetRect(
                left = rect.left,
                top = rect.top,
                right = rect.right,
                bottom = rect.bottom,
            )
    }
}