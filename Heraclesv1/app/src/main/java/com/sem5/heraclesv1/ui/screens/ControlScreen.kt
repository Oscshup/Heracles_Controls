package com.sem5.heraclesv1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.DogAvatar
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.Joystick
import com.sem5.heraclesv1.control.StickVector
import com.sem5.heraclesv1.ui.components.GaitSelector
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.components.linkVisual
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.GridLine
import com.sem5.heraclesv1.ui.theme.MutedBlue
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnBronzeContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineStick
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Design 1c — twin-stick gamepad. Left stick drives, right stick points to turn. */
@Composable
fun ControlScreen(state: HeraclesState, onOpenLink: () -> Unit) {
    var left by remember { mutableStateOf(StickVector.Zero) }
    var right by remember { mutableStateOf(StickVector.Zero) }

    val pointing = right.magnitude > state.deadzone
    // Point-to-turn: ease the dog's facing toward the direction the right stick
    // points (shortest way round), and hold it when released.
    LaunchedEffect(pointing) {
        if (!pointing) return@LaunchedEffect
        while (true) {
            withFrameNanos { _ ->
                val target = right.headingDeg
                val cur = state.facing
                val delta = ((target - (cur % 360f) + 540f) % 360f) - 180f
                state.facing = cur + delta * 0.25f
            }
        }
    }

    val moving = left.magnitude > state.deadzone
    val speed = left.magnitude * state.maxSpeed * 2.4f
    val heading = ((state.facing % 360f) + 360f) % 360f

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        ActionRow(state, onOpenLink)
        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
            // ── left: translate ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Joystick(onChange = { left = it; state.drive(it, right) }) {
                    Icon(Icons.Rounded.OpenWith, null, tint = OnBronze, modifier = Modifier.size(24.dp))
                }
                Mono("TRANSLATE · ${format2(speed)} m/s", color = MutedBlue, fontSize = 9.sp)
            }

            // ── center: posture preview + gait ──
            Column(
                Modifier.weight(1f).fillMaxHeight().padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TurnStage(facing = state.facing, moveX = left.x, moveY = left.y, moving = moving)
                }
                Spacer(Modifier.height(10.dp))
                GaitSelector(state.gait, Modifier.width(320.dp)) { state.selectGait(it) }
            }

            // ── right: point to turn ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Joystick(
                    knobBrush = Brush.verticalGradient(listOf(OutlineStick, Color(0xFF16203A))),
                    onChange = { right = it; state.drive(left, it) },
                ) {
                    Icon(
                        Icons.Rounded.Navigation, null, tint = Bronze,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer { rotationZ = right.headingDeg },
                    )
                }
                Mono("POINT TO TURN · ${"%03d".format(heading.roundToInt())}°", color = MutedBlue, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun ActionRow(state: HeraclesState, onOpenLink: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        QuickAction("Sit", Icons.Rounded.AccessibilityNew) { state.sit() }
        QuickAction("Speak", Icons.Rounded.Campaign) { state.macro("Speak") }
        LinkPill(state, Modifier.weight(1f), onOpenLink)
        QuickAction("Rest", Icons.Rounded.Bedtime) { state.posture("Rest", 'Z') }
        QuickAction(
            "Mark", Icons.Rounded.Flag,
            container = BronzeContainer, content = OnBronzeContainer,
        ) { state.macro("Mark") }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    container: Color = NavyContainer,
    content: Color = OnNavy,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .width(96.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(container)
            .border(1.dp, OutlineStick, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(4.dp))
        Icon(icon, null, tint = content.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
        Text(label, color = content, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
    }
}

@Composable
private fun RowScope.LinkPill(state: HeraclesState, modifier: Modifier, onClick: () -> Unit) {
    val v = linkVisual(state.link, state.deviceName)
    Row(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(v.container)
            .border(1.dp, v.border, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(v.icon, null, tint = v.color, modifier = Modifier.size(19.dp))
        Column(Modifier.weight(1f)) {
            Text(v.title, color = v.color, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(v.subtitle, color = OnNavyVariant, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (state.available(state.reportsSignal)) {
            Mono("${state.rssi} dBm", color = OnNavyVariant, fontSize = 10.sp)
        }
    }
}

@Composable
private fun TurnStage(facing: Float, moveX: Float, moveY: Float, moving: Boolean) {
    val crouch = 1f - hypot(moveX, moveY).coerceIn(0f, 1f) * 0.03f
    Box(Modifier.size(190.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(190.dp).clip(CircleShape).border(1.dp, Color(0xFF1C2743), CircleShape))
        Box(Modifier.size(150.dp).clip(CircleShape).border(1.dp, GridLine, CircleShape))
        // rotating facing tick — shows where the face points
        Box(Modifier.size(190.dp).graphicsLayer { rotationZ = facing }, contentAlignment = Alignment.TopCenter) {
            Box(
                Modifier
                    .padding(top = 3.dp)
                    .width(2.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Bronze),
            )
        }
        DogAvatar(headingDeg = facing, moveX = moveX, moveY = moveY, moving = moving, scale = crouch)
    }
}

private fun format2(v: Float): String = String.format(Locale.US, "%.2f", v)
