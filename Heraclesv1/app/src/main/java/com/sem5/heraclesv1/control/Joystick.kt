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
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeGradientEnd
import com.sem5.heraclesv1.ui.theme.FieldNavy
import com.sem5.heraclesv1.ui.theme.OutlineDim
import com.sem5.heraclesv1.ui.theme.OutlineStick
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A normalized joystick reading. [x]/[y] are in -1..1 with +y pointing *down*
 * (screen space), so forward/up is negative y — matching the drive mapping.
 */
data class StickVector(val x: Float, val y: Float) {
    val magnitude: Float get() = min(1f, hypot(x, y))

    /** Compass-style heading: 0° = forward (up), increasing clockwise. */
    val headingDeg: Float
        get() = if (x == 0f && y == 0f) 0f
        else ((Math.toDegrees(atan2(x.toDouble(), (-y).toDouble())).toFloat()) + 360f) % 360f

    val active: Boolean get() = magnitude > 0f

    companion object {
        val Zero = StickVector(0f, 0f)
    }
}

/**
 * Draggable analog stick. Grab it anywhere inside the well; the knob follows
 * (clamped to the ring) and snaps home on release. Emits a [StickVector] on
 * every change, including the Zero on release so the caller can stop the robot.
 */
@Composable
fun Joystick(
    modifier: Modifier = Modifier,
    size: Dp = 184.dp,
    knobSize: Dp = 72.dp,
    knobBrush: Brush = Brush.verticalGradient(listOf(Bronze, BronzeGradientEnd)),
    onChange: (StickVector) -> Unit,
    knobContent: @Composable BoxScope.() -> Unit = {},
) {
    val density = LocalDensity.current
    val radiusPx = with(density) { (size / 2 - knobSize / 2 - 6.dp).toPx() }
    var offset by remember { mutableStateOf(Offset.Zero) }

    fun emit() {
        onChange(StickVector((offset.x / radiusPx).coerceIn(-1f, 1f), (offset.y / radiusPx).coerceIn(-1f, 1f)))
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF16203A), FieldNavy)))
            .border(1.dp, OutlineStick, CircleShape)
            .pointerInput(radiusPx) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                detectDragGestures(
                    onDragStart = { pos -> offset = clampToRadius(pos - center, radiusPx); emit() },
                    onDrag = { change, drag ->
                        change.consume()
                        offset = clampToRadius(offset + drag, radiusPx); emit()
                    },
                    onDragEnd = { offset = Offset.Zero; emit() },
                    onDragCancel = { offset = Offset.Zero; emit() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // dashed inner guide ring
        Box(
            Modifier
                .fillMaxSize()
                .padding(20.dp)
                .border(1.dp, OutlineDim, CircleShape),
        )
        // the thumb knob
        Box(
            Modifier
                .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                .shadow(8.dp, CircleShape)
                .size(knobSize)
                .clip(CircleShape)
                .background(knobBrush),
            contentAlignment = Alignment.Center,
            content = knobContent,
        )
    }
}

private fun clampToRadius(v: Offset, r: Float): Offset {
    val m = hypot(v.x, v.y)
    return if (m > r && m > 0f) Offset(v.x / m * r, v.y / m * r) else v
}
