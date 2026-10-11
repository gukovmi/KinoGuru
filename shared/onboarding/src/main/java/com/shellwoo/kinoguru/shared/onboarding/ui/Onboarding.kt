package com.shellwoo.kinoguru.shared.onboarding.ui

import android.view.View
import android.view.ViewTreeObserver
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.view.marginBottom
import androidx.core.view.marginEnd
import androidx.core.view.marginStart
import androidx.core.view.marginTop
import com.shellwoo.kinoguru.core.ui.ext.getInsetTop
import com.shellwoo.kinoguru.core.ui.ext.getLeftOnWindow
import com.shellwoo.kinoguru.core.ui.ext.getTopOnWindow
import com.shellwoo.kinoguru.shared.onboarding.R

private const val LINE_WIDTH = 4f
private const val LINE_DASH_INTERVAL = 20f
private const val LINE_HEIGHT = 200f

@Composable
fun Onboarding(
    target: View,
    description: String,
    onOkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var holeRect by remember { mutableStateOf(Rect.Zero) }

    DisposableEffect(target) {
        val measureListener = ViewTreeObserver.OnGlobalLayoutListener {
            holeRect = measureHole(target)
        }
        target.viewTreeObserver.addOnGlobalLayoutListener(measureListener)
        holeRect = measureHole(target)
        onDispose { target.viewTreeObserver.removeOnGlobalLayoutListener(measureListener) }
    }

    val lineColor = MaterialTheme.colorScheme.onPrimary
    val overlayColor = MaterialTheme.colorScheme.scrim

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onOkClick)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = overlayColor)
            if (holeRect != Rect.Zero) {
                drawRect(
                    color = Color.Transparent,
                    topLeft = holeRect.topLeft,
                    size = holeRect.size,
                    blendMode = BlendMode.Clear,
                )
                drawOnboardingLine(holeRect = holeRect, lineColor = lineColor)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(x = 0, y = (holeRect.bottom + LINE_HEIGHT).toInt()) }
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(top = 8.dp),
            )

            Button(
                onClick = onOkClick,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(text = stringResource(R.string.onboarding_ok))
            }
        }
    }
}

private fun measureHole(target: View): Rect {
    val left = target.getLeftOnWindow().toFloat() - target.marginStart - target.paddingStart
    val horizontalExtraSpace = target.marginStart + target.paddingStart + target.marginEnd + target.paddingEnd

    val top = target.getTopOnWindow().toFloat() - target.getInsetTop() - target.marginTop
    val verticalExtraSpace = target.marginBottom + target.marginTop

    return Rect(
        left = left,
        top = top,
        right = left + target.measuredWidth + horizontalExtraSpace,
        bottom = top + target.measuredHeight + verticalExtraSpace,
    )
}

private fun DrawScope.drawOnboardingLine(holeRect: Rect, lineColor: Color) {
    val lineLeft = (holeRect.left + holeRect.right) / 2
    drawLine(
        color = lineColor,
        start = Offset(x = lineLeft, y = holeRect.bottom),
        end = Offset(x = lineLeft, y = holeRect.bottom + LINE_HEIGHT),
        strokeWidth = LINE_WIDTH,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(LINE_DASH_INTERVAL, LINE_DASH_INTERVAL)),
    )
}