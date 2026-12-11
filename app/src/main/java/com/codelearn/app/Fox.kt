package com.codelearn.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.viewinterop.AndroidView
import android.net.Uri
import android.widget.VideoView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Fox tutor: asli fox ki image, mood ke hisaab se harkat aur emoji reaction. */
@Composable
fun FoxTutorOverlay(mood: Mood, tip: String, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "fox")
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val wiggle by transition.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(200), RepeatMode.Reverse),
        label = "wiggle"
    )

    val rot: Float
    val scale: Float
    val dy: Float
    val emoji: String
    when (mood) {
        Mood.HAPPY -> { rot = wiggle * 8f; scale = 1f + bob * 0.06f; dy = -bob * 10f; emoji = "😄" }
        Mood.LAUGH -> { rot = wiggle * 12f; scale = 1.02f; dy = -bob * 6f; emoji = "😂" }
        Mood.SAD -> { rot = -12f; scale = 0.95f; dy = 6f; emoji = "😢" }
        Mood.THINK -> { rot = 10f; scale = 1f; dy = -bob * 3f; emoji = "🤔" }
        Mood.CURIOUS -> { rot = -6f + bob * 4f; scale = 1.03f; dy = -bob * 4f; emoji = "👀" }
        else -> { rot = 0f; scale = 1f; dy = -bob * 6f; emoji = "🦊" }
    }

    Row(modifier, verticalAlignment = androidx.compose.ui.Alignment.Bottom) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.Start) {
            Text(emoji, fontSize = 22.sp)
            val clip = when (mood) {
                Mood.HAPPY -> R.raw.fox_happy
                Mood.SAD -> R.raw.fox_sad
                Mood.THINK, Mood.LAUGH -> R.raw.fox_sly
                Mood.CURIOUS -> R.raw.fox_curious
                else -> R.raw.fox_cute
            }
            key(clip) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.parse("android.resource://" + ctx.packageName + "/" + clip))
                            setOnPreparedListener { mp ->
                                mp.isLooping = false
                                mp.setVolume(0f, 0f)
                                start()
                            }
                        }
                    },
                    modifier = Modifier
                        .size(150.dp)
                        .offset(y = dy.dp)
                        .graphicsLayer { rotationZ = rot; scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, Color(0xFFDFC0B9), RoundedCornerShape(18.dp))
                        .clickable { onTap() }
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Text(tip, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                fontSize = 13.sp, color = Color(0xFF241916))
        }
    }
}
