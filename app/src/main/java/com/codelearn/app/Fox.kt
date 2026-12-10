package com.codelearn.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FOX_BODY = Color(0xFFE8703A)
private val FOX_EAR = Color(0xFFB4432C)
private val FOX_MUZZLE = Color(0xFFFFF3E8)
private val FOX_INK = Color(0xFF241916)
private val FOX_CHEEK = Color(0xFFFF9AA2)
private val FOX_TEAR = Color(0xFF60A5FA)

/**
 * Fox tutor, bottom-left dock mein. Chehra mood ke hisaab se badalta hai.
 * Tap karne par agli tip dikhti hai. Pehle wale TutorOverlay (Pixo) ki jagah lagta hai.
 */
@Composable
fun FoxTutorOverlay(mood: Mood, tip: String, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "fox")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "bob"
    )
    Row(
        modifier = modifier.clickable { onTap() },
        verticalAlignment = Alignment.Bottom
    ) {
        Canvas(
            modifier = Modifier
                .size(72.dp)
                .offset(y = bob.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(2.dp, FOX_BODY, RoundedCornerShape(20.dp))
        ) { drawFox(mood) }
        Spacer(Modifier.width(8.dp))
        Column(
            Modifier
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.dp, Color(0xFFDFC0B9), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(tip, color = FOX_INK, fontSize = 13.sp)
        }
    }
}

private fun DrawScope.drawFox(mood: Mood) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val stroke = w * 0.035f

    // Kaan
    listOf(-1f, 1f).forEach { s ->
        val ear = Path().apply {
            moveTo(cx + s * w * 0.30f, h * 0.36f)
            lineTo(cx + s * w * 0.34f, h * 0.06f)
            lineTo(cx + s * w * 0.08f, h * 0.26f)
            close()
        }
        drawPath(ear, FOX_BODY)
    }
    // Sir
    drawCircle(FOX_BODY, radius = w * 0.34f, center = Offset(cx, h * 0.55f))
    // Muh ka hissa
    drawCircle(FOX_MUZZLE, radius = w * 0.18f, center = Offset(cx, h * 0.68f))
    // Naak
    drawCircle(FOX_INK, radius = w * 0.04f, center = Offset(cx, h * 0.62f))

    val eyeY = h * 0.48f
    val eyeDx = w * 0.15f
    val eyeR = w * 0.045f
    val happyEyes = mood == Mood.HAPPY || mood == Mood.LAUGH
    if (happyEyes) {
        // ^ ^ aankhein
        listOf(-1f, 1f).forEach { s ->
            drawArc(
                color = FOX_INK,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx + s * eyeDx - eyeR * 1.6f, eyeY - eyeR * 1.2f),
                size = Size(eyeR * 3.2f, eyeR * 2.4f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    } else {
        val look = if (mood == Mood.THINK) -w * 0.02f else 0f
        drawCircle(FOX_INK, radius = eyeR, center = Offset(cx - eyeDx + look, eyeY))
        drawCircle(FOX_INK, radius = eyeR, center = Offset(cx + eyeDx + look, eyeY))
        drawCircle(Color.White, radius = eyeR * 0.35f, center = Offset(cx - eyeDx + look + eyeR * 0.3f, eyeY - eyeR * 0.3f))
        drawCircle(Color.White, radius = eyeR * 0.35f, center = Offset(cx + eyeDx + look + eyeR * 0.3f, eyeY - eyeR * 0.3f))
    }

    // Gaal (khushi mein)
    if (happyEyes) {
        drawCircle(FOX_CHEEK, radius = w * 0.06f, center = Offset(cx - w * 0.24f, h * 0.60f))
        drawCircle(FOX_CHEEK, radius = w * 0.06f, center = Offset(cx + w * 0.24f, h * 0.60f))
    }

    // Aansu (udaas)
    if (mood == Mood.SAD) {
        drawCircle(FOX_TEAR, radius = w * 0.03f, center = Offset(cx + eyeDx, eyeY + eyeR * 2.2f))
    }

    // Mooh
    val mouthY = h * 0.74f
    when (mood) {
        Mood.LAUGH -> drawArc(
            color = FOX_INK, startAngle = 0f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(cx - w * 0.09f, mouthY - w * 0.06f), size = Size(w * 0.18f, w * 0.12f)
        )
        Mood.HAPPY -> drawArc(
            color = FOX_INK, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(cx - w * 0.09f, mouthY - w * 0.06f), size = Size(w * 0.18f, w * 0.12f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        Mood.SAD -> drawArc(
            color = FOX_INK, startAngle = 200f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(cx - w * 0.09f, mouthY), size = Size(w * 0.18f, w * 0.12f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        Mood.THINK -> drawCircle(FOX_INK, radius = w * 0.03f, center = Offset(cx, mouthY))
        else -> drawLine(
            color = FOX_INK,
            start = Offset(cx - w * 0.07f, mouthY),
            end = Offset(cx + w * 0.07f, mouthY),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
