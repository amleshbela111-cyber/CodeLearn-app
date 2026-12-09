package com.codelearn.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pixo ka mood, jo chehre par dikhta hai:
 * IDLE = normal, CURIOUS = option select kiya (sochta hai), HAPPY = sahi jawab,
 * SAD = galat jawab (aansu), THINK = "Dekh lo" (sochta hai), LAUGH = lesson khatam.
 */
enum class Mood { IDLE, CURIOUS, HAPPY, SAD, THINK, LAUGH }

/** Ek limb (haath ya pair). rad 0 = neeche, positive = right, PI = upar. End point lautata hai. */
private fun DrawScope.limb(from: Offset, rad: Float, len: Float, color: Color, width: Float): Offset {
    val end = Offset(from.x + sin(rad) * len, from.y + cos(rad) * len)
    drawLine(color = color, start = from, end = end, strokeWidth = width, cap = StrokeCap.Round)
    return end
}

/**
 * Pixo: robot tutor.
 * - IDLE: chalta hai aur haath hilata hai
 * - CURIOUS: aankhein badi, option chuna jaa raha hai
 * - HAPPY: sahi jawab, uchhalta hai, muskurata hai, gaal laal
 * - SAD: galat jawab, aankh mein aansu, bhaunhein tirchhi
 * - THINK: "Dekh lo", aankh upar, mooh gol
 * - LAUGH: lesson khatam, tez jhatke ke saath hansta hai
 */
@Composable
fun Pixo(mood: Mood, size: Dp = 64.dp, modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "pixo")
    val bob by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val walk by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "walk"
    )
    val wave by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )
    val laugh by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(260, easing = LinearEasing), RepeatMode.Restart),
        label = "laugh"
    )
    val blink by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes<Float> {
                durationMillis = 3200
                0f at 0
                0f at 2950
                1f at 3000
                0f at 3070
            },
            RepeatMode.Restart
        ),
        label = "blink"
    )

    val jump = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(mood) {
        when (mood) {
            Mood.HAPPY, Mood.LAUGH -> {
                jump.animateTo(-18f, tween(160))
                jump.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = 300f))
            }
            Mood.SAD -> {
                repeat(3) {
                    shake.animateTo(9f, tween(60))
                    shake.animateTo(-9f, tween(60))
                }
                shake.animateTo(0f, tween(60))
            }
            else -> Unit
        }
    }

    val walking = mood == Mood.IDLE
    val waving = mood == Mood.IDLE || mood == Mood.HAPPY || mood == Mood.LAUGH

    Canvas(
        modifier
            .size(size)
            .graphicsLayer {
                translationX = shake.value + if (walking) sin(walk) * 6f else 0f
                translationY = jump.value
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val jiggle = if (mood == Mood.LAUGH) abs(sin(laugh)) * h * 0.05f else 0f
        val by = -h * 0.04f * bob - jiggle
        val bodyTop = h * 0.26f + by
        val bodyBottom = bodyTop + h * 0.62f
        val shoulderY = bodyTop + h * 0.24f

        // Pair (legs)
        val legSwing = if (walking) sin(walk) * 0.45f else 0f
        val legLen = h * 0.15f
        val legW = w * 0.08f
        val footR = w * 0.07f
        val lFoot = limb(Offset(w * 0.40f, bodyBottom - h * 0.02f), legSwing, legLen, VIOLET, legW)
        val rFoot = limb(Offset(w * 0.60f, bodyBottom - h * 0.02f), -legSwing, legLen, VIOLET, legW)
        drawCircle(GOLD, footR, lFoot)
        drawCircle(GOLD, footR, rFoot)

        // Antenna
        drawLine(
            color = PINK,
            start = Offset(w / 2f, bodyTop),
            end = Offset(w / 2f, h * 0.10f + by),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
        drawCircle(color = PINK, radius = w * 0.07f, center = Offset(w / 2f, h * 0.08f + by))

        // Body
        drawRoundRect(
            brush = Brush.linearGradient(listOf(CYAN, VIOLET)),
            topLeft = Offset(w * 0.14f, bodyTop),
            size = Size(w * 0.72f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.2f)
        )

        // Haath
        val armLen = h * 0.22f
        val armW = w * 0.07f
        val armWave = if (waving) sin(wave) * 0.4f else 0f
        val lHand = limb(Offset(w * 0.14f, shoulderY), -0.55f + armWave * 0.3f, armLen, VIOLET, armW)
        val rHand = limb(
            Offset(w * 0.86f, shoulderY),
            if (waving) 2.5f + armWave else 0.55f,
            armLen,
            VIOLET,
            armW
        )
        drawCircle(GOLD, w * 0.075f, lHand)
        drawCircle(GOLD, w * 0.075f, rHand)

        // ---- Chehra ----
        val eyeY = bodyTop + h * 0.24f
        val eyeR = w * 0.11f
        val lx = w * 0.38f
        val rx = w * 0.62f
        val browW = w * 0.04f

        // Bhaunhein (mood ke hisaab se)
        when (mood) {
            Mood.SAD -> {
                drawLine(INK, Offset(lx - eyeR, eyeY - eyeR * 1.0f), Offset(lx + eyeR * 0.9f, eyeY - eyeR * 1.6f),
                    strokeWidth = browW, cap = StrokeCap.Round)
                drawLine(INK, Offset(rx + eyeR, eyeY - eyeR * 1.0f), Offset(rx - eyeR * 0.9f, eyeY - eyeR * 1.6f),
                    strokeWidth = browW, cap = StrokeCap.Round)
            }
            Mood.HAPPY, Mood.LAUGH -> {
                drawLine(INK, Offset(lx - eyeR, eyeY - eyeR * 1.5f), Offset(lx + eyeR, eyeY - eyeR * 1.5f),
                    strokeWidth = browW, cap = StrokeCap.Round)
                drawLine(INK, Offset(rx - eyeR, eyeY - eyeR * 1.5f), Offset(rx + eyeR, eyeY - eyeR * 1.5f),
                    strokeWidth = browW, cap = StrokeCap.Round)
            }
            Mood.THINK -> {
                drawLine(INK, Offset(lx - eyeR, eyeY - eyeR * 1.3f), Offset(lx + eyeR, eyeY - eyeR * 1.3f),
                    strokeWidth = browW, cap = StrokeCap.Round)
                drawLine(INK, Offset(rx - eyeR, eyeY - eyeR * 1.9f), Offset(rx + eyeR, eyeY - eyeR * 1.9f),
                    strokeWidth = browW, cap = StrokeCap.Round)
            }
            Mood.CURIOUS -> {
                drawLine(INK, Offset(lx - eyeR, eyeY - eyeR * 1.7f), Offset(lx + eyeR, eyeY - eyeR * 1.7f),
                    strokeWidth = browW, cap = StrokeCap.Round)
                drawLine(INK, Offset(rx - eyeR, eyeY - eyeR * 1.7f), Offset(rx + eyeR, eyeY - eyeR * 1.7f),
                    strokeWidth = browW, cap = StrokeCap.Round)
            }
            else -> Unit
        }

        if (mood == Mood.LAUGH) {
            // ^ ^ aankhein
            val eyeStroke = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
            val pl = Path().apply {
                moveTo(lx - eyeR, eyeY + eyeR * 0.4f)
                quadraticBezierTo(lx, eyeY - eyeR * 0.9f, lx + eyeR, eyeY + eyeR * 0.4f)
            }
            val pr = Path().apply {
                moveTo(rx - eyeR, eyeY + eyeR * 0.4f)
                quadraticBezierTo(rx, eyeY - eyeR * 0.9f, rx + eyeR, eyeY + eyeR * 0.4f)
            }
            drawPath(pl, INK, style = eyeStroke)
            drawPath(pr, INK, style = eyeStroke)
        } else if (blink < 0.5f) {
            // Band aankhein (blink)
            drawLine(INK, Offset(lx - eyeR, eyeY), Offset(lx + eyeR, eyeY),
                strokeWidth = w * 0.03f, cap = StrokeCap.Round)
            drawLine(INK, Offset(rx - eyeR, eyeY), Offset(rx + eyeR, eyeY),
                strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        } else {
            val r = if (mood == Mood.CURIOUS) eyeR * 1.15f else eyeR
            drawCircle(Color.White, r, Offset(lx, eyeY))
            drawCircle(Color.White, r, Offset(rx, eyeY))
            val look = when (mood) {
                Mood.THINK -> Offset(w * 0.04f, -w * 0.04f)
                Mood.SAD -> Offset(0f, w * 0.035f)
                else -> Offset(0f, 0f)
            }
            val pl = Offset(lx, eyeY) + look
            val pr = Offset(rx, eyeY) + look
            drawCircle(INK, w * 0.05f, pl)
            drawCircle(INK, w * 0.05f, pr)
            if (mood == Mood.HAPPY) {
                // Chamakti aankh ka highlight
                drawCircle(Color.White, w * 0.018f, pl + Offset(-w * 0.015f, -w * 0.015f))
                drawCircle(Color.White, w * 0.018f, pr + Offset(-w * 0.015f, -w * 0.015f))
            }
        }

        // Aansu (galat jawab par)
        if (mood == Mood.SAD) {
            drawCircle(BLUE, w * 0.04f, Offset(lx + eyeR * 0.5f, eyeY + eyeR * 1.7f))
        }

        // Gaal (khushi mein zyada laal)
        val blush = if (mood == Mood.HAPPY || mood == Mood.LAUGH) 0.6f else 0.35f
        drawCircle(PINK.copy(alpha = blush), w * 0.07f, Offset(w * 0.27f, eyeY + w * 0.13f))
        drawCircle(PINK.copy(alpha = blush), w * 0.07f, Offset(w * 0.73f, eyeY + w * 0.13f))

        // Mooh
        val mY = bodyTop + h * 0.42f
        val mouthStroke = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
        when (mood) {
            Mood.LAUGH -> {
                val open = w * (0.10f + 0.06f * abs(sin(laugh)))
                val mouth = Path().apply {
                    moveTo(w * 0.36f, mY)
                    lineTo(w * 0.64f, mY)
                    quadraticBezierTo(w * 0.5f, mY + open * 2.2f, w * 0.36f, mY)
                    close()
                }
                drawPath(mouth, INK)
            }
            Mood.HAPPY -> {
                val p = Path().apply {
                    moveTo(w * 0.36f, mY)
                    quadraticBezierTo(w * 0.5f, mY + w * 0.18f, w * 0.64f, mY)
                }
                drawPath(p, INK, style = mouthStroke)
            }
            Mood.SAD -> {
                val p = Path().apply {
                    moveTo(w * 0.40f, mY + w * 0.04f)
                    quadraticBezierTo(w * 0.5f, mY - w * 0.10f, w * 0.60f, mY + w * 0.04f)
                }
                drawPath(p, INK, style = mouthStroke)
            }
            Mood.THINK -> {
                val p = Path().apply {
                    moveTo(w * 0.42f, mY)
                    lineTo(w * 0.58f, mY - w * 0.02f)
                }
                drawPath(p, INK, style = mouthStroke)
            }
            Mood.CURIOUS -> {
                drawCircle(INK, w * 0.04f, Offset(w * 0.5f, mY), style = Stroke(width = w * 0.03f))
            }
            else -> {
                val p = Path().apply {
                    moveTo(w * 0.42f, mY)
                    quadraticBezierTo(w * 0.5f, mY + w * 0.05f, w * 0.58f, mY)
                }
                drawPath(p, INK, style = mouthStroke)
            }
        }
    }
}

/**
 * Pixo ka bubble + character. Har screen par overlay rehta hai.
 * Bubble 4.5 second baad chhup jata hai; Pixo par tap karke agli tip.
 */
@Composable
fun TutorOverlay(mood: Mood, tip: String, onTap: () -> Unit, modifier: Modifier = Modifier) {
    var bubble by remember(tip) { mutableStateOf(true) }
    LaunchedEffect(tip) {
        bubble = true
        delay(4500)
        bubble = false
    }
    Row(modifier, verticalAlignment = Alignment.Top) {
        AnimatedVisibility(visible = bubble) {
            Column(
                Modifier.widthIn(max = 180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CARD)
                    .border(2.dp, VIOLET, RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Text("PIXO", color = VIOLET, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                Text(tip, color = INK, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.width(6.dp))
        Pixo(mood, 64.dp, Modifier.tappable { onTap() })
    }
}
