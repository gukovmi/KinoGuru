package com.shellwoo.kinoguru.shared.onboarding.ui

import android.view.View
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.shellwoo.kinoguru.core.ui.ext.getScreenOffset
import com.shellwoo.kinoguru.shared.onboarding.R

private const val LINE_WIDTH = 4f
private const val LINE_DASH_INTERVAL = 20f
private const val LINE_HEIGHT = 200f

@Composable
fun Onboarding(
    targetRect: TargetRect,
    description: String,
    onOkClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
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

            val rect = targetRect.toHoleRect(view)
            drawRect(
                color = Color.Transparent,
                topLeft = rect.topLeft,
                size = rect.size,
                blendMode = BlendMode.Clear,
            )
            drawOnboardingLine(holeRect = rect, lineColor = lineColor)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(x = 0, y = (targetRect.toHoleRect(view).bottom + LINE_HEIGHT).toInt()) }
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

private fun TargetRect.toHoleRect(view: View): Rect =
    TargetRect.toRect(this).translate(-view.getScreenOffset())