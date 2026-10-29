package com.sem5.heraclesv1.control

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sem5.heraclesv1.ui.theme.NavyBackground
import com.sem5.heraclesv1.ui.theme.NavyContainerHigh
import com.sem5.heraclesv1.ui.theme.OutlineControl
import com.sem5.heraclesv1.ui.theme.StickRing
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

/** Normalized stick reading: x/y in -1..1 with +y pointing down (screen space). */
data class StickVector(val x: Float, val y: Float) {
    val magnitude: Float get() = min(1f, hypot(x, y))

    /** Compass heading: 0 degrees = up/forward, increasing clockwise. */
    val headingDeg: Float
        get() = if (x == 0f && y == 0f) 0f
        else ((Math.toDegrees(atan2(x.toDouble(), (-y).toDouble())).toFloat()) + 360f) % 360f

    companion object { val Zero = StickVector(0f, 0f) }
}

/** Reference geometry from the handoff: a 210dp well with an 80dp thumb. */
object StickSpec {
    val Reference: Dp = 210.dp
    const val KnobRatio = 80f / 210f
    const val RingInsetRatio = 22f / 210f
    const val DetailInsetRatio = 10f / 210f
    const val NeedleLengthRatio = 22f / 210f
}

/**
 * Analog stick. Everything scales off [size] so the same component fits a small
 * landscape phone and a tablet: thumb, dashed ring and clamp radius are all
 * ratios of the well, keeping the 210/80 proportions from the design.
 */
@Composable
fun Joystick(
    onChange: (StickVector) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = StickSpec.Reference,
    knobSize: Dp = size * StickSpec.KnobRatio,
    knobBrush: Brush = Brush.verticalGradient(listOf(Color(0xFFE0B15C), Color(0xFFA87C34))),
    knobBorder: Color? = null,
    onPress: () -> Unit = {},
    decoration: @Composable BoxScope.() -> Unit = {},
    knobContent: @Composable BoxScope.() -> Unit = {},
) {
    val density = LocalDensity.current
    val clampPx = with(density) { (size / 2 - knobSize / 2 - 2.dp).toPx() }
    var offset by remember(clampPx) { mutableStateOf(Offset.Zero) }

    fun emit() {
        onChange(StickVector((offset.x / clampPx).coerceIn(-1f, 1f), (offset.y / clampPx).coerceIn(-1f, 1f)))
    }

    Box(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(NavyContainerHigh, NavyBackground)))
            .border(1.dp, OutlineControl, CircleShape)
            .then(
                if (!enabled) Modifier else Modifier.pointerInput(clampPx) {
                    val centre = Offset(this.size.width / 2f, this.size.height / 2f)
                    detectDragGestures(
                        onDragStart = { pos ->
                            onPress()
                            offset = clampToRadius(pos - centre, clampPx); emit()
                        },
                        onDrag = { change, drag ->
                            change.consume()
                            offset = clampToRadius(offset + drag, clampPx); emit()
                        },
                        onDragEnd = { offset = Offset.Zero; emit() },
                        onDragCancel = { offset = Offset.Zero; emit() },
                    )
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(size * StickSpec.RingInsetRatio)
                .border(1.dp, StickRing, CircleShape)
        )
        decoration()
        Box(
            Modifier
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                .shadow(8.dp, CircleShape)
                .size(knobSize)
                .clip(CircleShape)
                .background(knobBrush)
                .then(if (knobBorder != null) Modifier.border(1.dp, knobBorder, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
            content = knobContent,
        )
    }
}

private fun clampToRadius(v: Offset, r: Float): Offset {
    val m = hypot(v.x, v.y)
    return if (m > r && m > 0f) Offset(v.x / m * r, v.y / m * r) else v
}
