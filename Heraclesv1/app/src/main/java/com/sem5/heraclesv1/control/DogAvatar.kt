package com.sem5.heraclesv1.control

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.PawGrey

/**
 * A stylized top-down quadruped.
 *
 * - [headingDeg] rotates the whole body — the *face* points this way (driven by
 *   the point-to-turn stick).
 * - [moveX]/[moveY] (-1..1, +y = down) slide it across the stage in screen space,
 *   so it visibly steps forward / back / left / right with the movement stick.
 * - It pads its paws whenever [moving].
 */
@Composable
fun DogAvatar(
    modifier: Modifier = Modifier,
    headingDeg: Float,
    moveX: Float = 0f,
    moveY: Float = 0f,
    moving: Boolean,
    scale: Float = 1f,
    amplitude: Dp = 18.dp,
) {
    val transition = rememberInfiniteTransition(label = "gait")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "phase",
    )
    val a = if (moving) phase else 0f
    val b = if (moving) 1f - phase else 0f

    Box(
        modifier
            .size(66.dp, 82.dp)
            .graphicsLayer {
                val amp = amplitude.toPx()
                rotationZ = headingDeg
                translationX = moveX * amp
                translationY = moveY * amp
                scaleX = scale
                scaleY = scale
            },
    ) {
        // torso
        Box(
            Modifier
                .offset(15.dp, 16.dp)
                .size(36.dp, 52.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color(0xFF1E2C49))
                .border(1.dp, Bronze.copy(alpha = 0.5f), RoundedCornerShape(15.dp)),
        )
        // head — sits at the "front", so it leads wherever the body points
        Box(
            Modifier
                .offset(23.dp, 0.dp)
                .size(20.dp, 19.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Bronze),
        )
        // paws — diagonal pairs pad out of phase
        Paw(7.dp, 22.dp, 3.dp * a)
        Paw(50.dp, 22.dp, 3.dp * b)
        Paw(7.dp, 66.dp, 3.dp * b)
        Paw(50.dp, 66.dp, 3.dp * a)
    }
}

@Composable
private fun Paw(x: Dp, y: Dp, lift: Dp) {
    Box(
        Modifier
            .offset(x, y - lift)
            .size(9.dp)
            .clip(RoundedCornerShape(50))
            .background(PawGrey),
    )
}
