package com.codelearn.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Dabane par item thoda chhota hota hai, chhodne par spring se wapas aata hai. */
@Composable
fun Modifier.bounce(src: MutableInteractionSource): Modifier {
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f),
        label = "bounce"
    )
    return this.graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

/** Kisi bhi box/chip/card ko tappable + bounce banata hai. */
@Composable
fun Modifier.tappable(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    return this.bounce(src).clickable(
        interactionSource = src,
        indication = null,
        enabled = enabled,
        onClick = onClick
    )
}

/** Animated gradient button, sab main CTA ke liye. */
@Composable
fun BounceButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val src = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = src,
        colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = LOCK),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.bounce(src)
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** App ka logo: gradient tile par "</>" code symbol. */
@Composable
fun AppLogo(size: Dp = 56.dp) {
    Box(
        Modifier.size(size)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(CYAN, VIOLET, PINK)), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "</>",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.32f).sp
        )
    }
}
