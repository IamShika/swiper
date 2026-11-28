package com.swiper.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

/** The pink trash can from the design, drawn instead of shipped as an asset. */
@Composable
fun TrashCanIcon(modifier: Modifier = Modifier, color: Color = Pink) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.09f

        drawLine(color, Offset(w * 0.2f, h * 0.26f), Offset(w * 0.8f, h * 0.26f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.42f, h * 0.26f), Offset(w * 0.42f, h * 0.14f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.58f, h * 0.26f), Offset(w * 0.58f, h * 0.14f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.42f, h * 0.14f), Offset(w * 0.58f, h * 0.14f), strokeWidth = strokeWidth, cap = StrokeCap.Round)

        val body = Path().apply {
            moveTo(w * 0.26f, h * 0.34f)
            lineTo(w * 0.3f, h * 0.86f)
            quadraticTo(w * 0.31f, h * 0.93f, w * 0.38f, h * 0.93f)
            lineTo(w * 0.62f, h * 0.93f)
            quadraticTo(w * 0.69f, h * 0.93f, w * 0.7f, h * 0.86f)
            lineTo(w * 0.74f, h * 0.34f)
        }
        drawPath(body, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))

        drawLine(color, Offset(w * 0.42f, h * 0.45f), Offset(w * 0.42f, h * 0.8f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.58f, h * 0.45f), Offset(w * 0.58f, h * 0.8f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    }
}

/** The lime check mark used for "keep" and for the saved-space screen. */
@Composable
fun CheckIcon(modifier: Modifier = Modifier, color: Color = Lime) {
    Canvas(modifier) {
        val check = Path().apply {
            moveTo(size.width * 0.14f, size.height * 0.55f)
            lineTo(size.width * 0.4f, size.height * 0.82f)
            lineTo(size.width * 0.88f, size.height * 0.18f)
        }
        drawPath(
            path = check,
            color = color,
            style = Stroke(width = size.minDimension * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
