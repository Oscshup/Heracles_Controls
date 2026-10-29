package com.sem5.heraclesv1.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.Joystick
import com.sem5.heraclesv1.control.LinkState
import com.sem5.heraclesv1.control.StickSpec
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeBorder
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.ErrorBorder
import com.sem5.heraclesv1.ui.theme.ErrorContainerNavy
import com.sem5.heraclesv1.ui.theme.ErrorRose
import com.sem5.heraclesv1.ui.theme.ErrorSub
import com.sem5.heraclesv1.ui.theme.FacingNeedle
import com.sem5.heraclesv1.ui.theme.MutedBlue
import com.sem5.heraclesv1.ui.theme.NavyContainerHigh
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnBronzeContainer
import com.sem5.heraclesv1.ui.theme.OutlineControl
import com.sem5.heraclesv1.ui.theme.StickDetail
import com.sem5.heraclesv1.ui.theme.ThumbEnd
import java.util.Locale
import kotlin.math.roundToInt

private const val MIDDOT = "·"

/**
 * Page 1 - two sticks with the Tricks button between them.
 *
 * The handoff canvas is 1040x488 dp, which is bigger than any real phone in
 * landscape (a OnePlus 7 Pro is about 891x411 dp, a Galaxy S23 about 851x393).
 * The stick size is therefore derived from the space actually available, so the
 * layout never runs off the edge of the screen.
 *
 * Note: the handoff puts WALK on the left and TURN on the right. They are
 * swapped here on request, so WALK sits on the right and TURN on the left.
 */
@Composable
fun ControllerPage(state: HeraclesState) {
    val enabled = state.isLive
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 700.dp
        val hPad = if (compact) 12.dp else 26.dp
        val captionBlock = 28.dp
        val tricksMin = if (compact) 120.dp else 170.dp
        val gaps = 24.dp

        val byHeight = maxHeight - captionBlock
        val byWidth = (maxWidth - hPad * 2 - tricksMin - gaps) / 2
        val stick = minOf(StickSpec.Reference, byHeight, byWidth).coerceAtLeast(96.dp)

        Row(
            Modifier.fillMaxSize().padding(horizontal = hPad),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TurnStick(state, enabled, stick)
            // weight, never fillMaxSize: the middle must leave room for both sticks
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TricksButton(state, enabled)
                Box(Modifier.height(if (compact) 12.dp else 24.dp))
            }
            WalkStick(state, enabled, stick)
        }
    }
}

@Composable
private fun WalkStick(state: HeraclesState, enabled: Boolean, size: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Joystick(
            onChange = { state.onWalk(it) },
            enabled = enabled,
            size = size,
            onPress = { state.onStickPressed() },
            knobBrush = Brush.verticalGradient(listOf(Bronze, ThumbEnd)),
            decoration = { Chevrons(size) },
            knobContent = {
                Icon(
                    Icons.Rounded.DirectionsWalk, null, tint = OnBronze,
                    modifier = Modifier.size(size * 0.124f),
                )
            },
        )
        Mono(
            "WALK " + MIDDOT + " " + String.format(Locale.US, "%.2f", state.speed) + " m/s",
            color = MutedBlue, fontSize = 10.sp, letterSpacing = 0.12.em,
        )
    }
}

@Composable
private fun TurnStick(state: HeraclesState, enabled: Boolean, size: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Joystick(
            onChange = { state.onTurn(it) },
            enabled = enabled,
            size = size,
            onPress = { state.onStickPressed() },
            knobBrush = Brush.verticalGradient(listOf(OutlineControl, NavyContainerHigh)),
            knobBorder = StickDetail,
            decoration = {
                Needle(state.facingDeg, size, 2.dp, FacingNeedle, true)
                Needle(state.aimDeg, size, 3.dp, Bronze, state.aiming)
            },
            knobContent = {
                Icon(
                    Icons.Rounded.Navigation, null, tint = Bronze,
                    modifier = Modifier.size(size * 0.124f).graphicsLayer { rotationZ = state.aimDeg },
                )
            },
        )
        Mono(
            if (state.aiming) "TURN " + MIDDOT + " aim " + deg(state.aimDeg)
            else "TURN " + MIDDOT + " point to face",
            color = MutedBlue, fontSize = 10.sp, letterSpacing = 0.12.em,
        )
    }
}

private fun deg(v: Float): String = String.format(Locale.US, "%03d", v.roundToInt() % 360) + "°"

/** Four faint chevrons at the rim of the walk stick. */
@Composable
private fun Chevrons(size: Dp) {
    val inset = size * StickSpec.DetailInsetRatio
    val glyph = size * 0.076f
    Box(Modifier.fillMaxSize()) {
        Icon(
            Icons.Rounded.KeyboardArrowUp, null, tint = StickDetail,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = inset).size(glyph),
        )
        Icon(
            Icons.Rounded.KeyboardArrowDown, null, tint = StickDetail,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = inset).size(glyph),
        )
        Icon(
            Icons.Rounded.KeyboardArrowLeft, null, tint = StickDetail,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = inset).size(glyph),
        )
        Icon(
            Icons.Rounded.KeyboardArrowRight, null, tint = StickDetail,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = inset).size(glyph),
        )
    }
}

/** A needle pinned to the rim, rotated around the stick centre. */
@Composable
private fun Needle(angle: Float, size: Dp, width: Dp, color: Color, visible: Boolean) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { rotationZ = angle; alpha = if (visible) 1f else 0f },
    ) {
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .width(width)
                .height(size * StickSpec.NeedleLengthRatio)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }
}

@Composable
private fun TricksButton(state: HeraclesState, enabled: Boolean) {
    val shape = RoundedCornerShape(24.dp)
    val label = if (state.trickRunning) {
        (state.runningTrickName ?: "Tricks") + " — " + (state.trickProgress * 100).roundToInt() + "%"
    } else {
        "Tricks"
    }
    Row(
        Modifier
            .alpha(if (enabled) 1f else 0.35f)
            .height(48.dp)
            .clip(shape)
            .background(BronzeContainer)
            .border(1.dp, BronzeBorder, shape)
            .clickable(enabled = enabled) { state.openTricksSheet() }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.MilitaryTech, null, tint = OnBronzeContainer, modifier = Modifier.size(19.dp))
        Text(
            label, color = OnBronzeContainer, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Floating banner shown on the Controller page while the link is down. */
@Composable
fun LostBanner(state: HeraclesState, onReconnect: () -> Unit) {
    val connecting = state.link == LinkState.Connecting
    val transition = rememberInfiniteTransition(label = "lost")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "pulse",
    )
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .clip(shape)
            .background(ErrorContainerNavy)
            .border(1.dp, ErrorBorder, shape)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            Icons.Rounded.LinkOff, null, tint = ErrorRose,
            modifier = Modifier.size(20.dp).alpha(pulse),
        )
        Column {
            Text(
                if (connecting) "Connecting to Heracles…" else "Connection lost",
                color = ErrorRose, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp,
            )
            Text(
                if (connecting) "attempt " + state.attempts + " " + MIDDOT + " SPP handshake"
                else "Heracles stopped and is holding position",
                color = ErrorSub, fontSize = 10.5.sp,
            )
        }
        val pillShape = RoundedCornerShape(17.dp)
        Row(
            Modifier
                .height(34.dp)
                .clip(pillShape)
                .background(Bronze)
                .clickable(enabled = !connecting, onClick = onReconnect)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Icons.Rounded.Refresh, null, tint = OnBronze, modifier = Modifier.size(16.dp))
            Text(
                if (connecting) "Waiting…" else "Reconnect",
                color = OnBronze, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp,
            )
        }
    }
}
