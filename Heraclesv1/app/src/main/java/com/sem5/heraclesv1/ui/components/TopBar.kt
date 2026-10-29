package com.sem5.heraclesv1.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AirlineSeatFlat
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.Posture
import com.sem5.heraclesv1.control.Tricks
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.Cinzel
import com.sem5.heraclesv1.ui.theme.ErrorBorder
import com.sem5.heraclesv1.ui.theme.ErrorContainerNavy
import com.sem5.heraclesv1.ui.theme.ErrorRose
import com.sem5.heraclesv1.ui.theme.MutedBlue
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineControl
import kotlin.math.roundToInt

/**
 * Global top bar: menu, wordmark + posture status, the three posture shortcuts
 * plus a Bluetooth shortcut, and the link chip.
 *
 * Sizes step down with the available width so the bar fits a small landscape
 * phone as well as the 1040dp design canvas. Below roughly 660dp the shortcut
 * buttons go icon-only and the link chip is dropped, because the Bluetooth
 * shortcut already carries the link state.
 *
 * The chip has no RSSI number, sparkline or signal bars: an HC-06 on Bluetooth
 * Classic cannot report signal strength on an open connection.
 */
@Composable
fun HeraclesTopBar(state: HeraclesState, onMenu: () -> Unit, onBluetooth: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val w = maxWidth
        val roomy = w >= 920.dp
        val tiny = w < 660.dp

        val shortcutWidth: Dp = if (roomy) 96.dp else if (tiny) 52.dp else 76.dp
        val showShortcutLabels = !tiny
        val chipWidth: Dp = if (roomy) 248.dp else 196.dp
        val showChip = !tiny
        val gap: Dp = if (tiny) 8.dp else 12.dp

        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyContainer)
                    .border(1.dp, OutlineControl, RoundedCornerShape(16.dp))
                    .clickable(onClick = onMenu),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Menu, "Open navigation", tint = OnNavy, modifier = Modifier.size(22.dp))
            }

            Column(Modifier.widthIn(max = 150.dp)) {
                Text(
                    "HERACLES",
                    color = Bronze,
                    fontFamily = Cinzel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.1.em,
                    maxLines = 1,
                )
                Box(Modifier.height(3.dp))
                Mono(
                    statusLine(state),
                    color = MutedBlue,
                    fontSize = 9.sp,
                    letterSpacing = 0.14.em,
                )
            }

            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShortcutButton(
                    "Stand", Icons.Rounded.AccessibilityNew, state.posture == Posture.Stand,
                    shortcutWidth, showShortcutLabels,
                ) { state.runTrick(Tricks[0]) }
                ShortcutButton(
                    "Lie down", Icons.Rounded.AirlineSeatFlat, state.posture == Posture.Lie,
                    shortcutWidth, showShortcutLabels,
                ) { state.runTrick(Tricks[2]) }
                ShortcutButton(
                    "Rest", Icons.Rounded.Bedtime, state.posture == Posture.Rest,
                    shortcutWidth, showShortcutLabels,
                ) { state.runTrick(Tricks[5]) }

                val v = linkVisual(state.link)
                val lost = !state.isLive
                ShortcutButton(
                    label = if (lost) "Connect" else "Bluetooth",
                    icon = v.icon,
                    active = false,
                    width = shortcutWidth,
                    showLabel = showShortcutLabels,
                    container = if (lost) ErrorContainerNavy else NavyContainer,
                    border = if (lost) ErrorBorder else OutlineControl,
                    iconTint = v.color,
                    textColor = if (lost) ErrorRose else OnNavy,
                    onClick = onBluetooth,
                )
            }

            if (showChip) LinkChip(state, chipWidth, onBluetooth)
        }
    }
}

private fun statusLine(state: HeraclesState): String {
    val name = state.runningTrickName
    return if (name != null && state.trickRunning) {
        name.uppercase() + "… " + (state.trickProgress * 100).roundToInt() + "%"
    } else {
        state.posture.label
    }
}

@Composable
private fun ShortcutButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    width: Dp,
    showLabel: Boolean,
    container: Color = NavyContainer,
    border: Color = OutlineControl,
    iconTint: Color = OnNavyVariant,
    textColor: Color = OnNavy,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = if (active) Bronze.copy(alpha = 0.14f) else container
    val bd = if (active) Bronze else border
    Row(
        Modifier
            .width(width)
            .height(48.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, bd, shape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, if (showLabel) null else label, tint = if (active) Bronze else iconTint, modifier = Modifier.size(20.dp))
        if (showLabel) {
            Text(
                label,
                color = if (active) Bronze else textColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LinkChip(state: HeraclesState, width: Dp, onClick: () -> Unit) {
    val v = linkVisual(state.link)
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .width(width)
            .height(48.dp)
            .clip(shape)
            .background(v.container)
            .border(1.dp, v.border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(v.icon, null, tint = v.color, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(
                v.title,
                color = v.color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Mono(
                state.deviceName ?: "no collar paired",
                color = OnNavyVariant,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}
