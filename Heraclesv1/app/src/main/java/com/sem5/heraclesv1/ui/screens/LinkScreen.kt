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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.LinkState
import com.sem5.heraclesv1.control.PairedDevice
import com.sem5.heraclesv1.ui.components.HeraclesCard
import com.sem5.heraclesv1.ui.components.SectionLabel
import com.sem5.heraclesv1.ui.components.linkVisual
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.ErrorContainerNavy
import com.sem5.heraclesv1.ui.theme.ErrorOutline
import com.sem5.heraclesv1.ui.theme.ErrorRose
import com.sem5.heraclesv1.ui.theme.FieldNavy
import com.sem5.heraclesv1.ui.theme.MutedBlueDim
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineDim
import com.sem5.heraclesv1.ui.theme.OutlineStick
import com.sem5.heraclesv1.ui.theme.PlexMono
import com.sem5.heraclesv1.ui.theme.Warn

/**
 * Design 1d — pairing. Adapted to the real HC-06: Bluetooth Classic exposes
 * *bonded* devices rather than a BLE scan, so "Find collar" enumerates paired
 * devices (after granting runtime permission) and tapping one opens the SPP link.
 */
@Composable
fun LinkScreen(state: HeraclesState, ensureBluetooth: (onReady: () -> Unit) -> Unit) {
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SummonPanel(
            state = state,
            modifier = Modifier.weight(0.85f).fillMaxHeight(),
            onPrimary = { ensureBluetooth { state.refreshDevices() } },
            onDrop = { state.dropLink() },
        )
        DevicesPanel(
            state = state,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            onRefresh = { ensureBluetooth { state.refreshDevices() } },
            onConnect = { device -> ensureBluetooth { state.connect(device) } },
        )
    }
}

@Composable
private fun SummonPanel(state: HeraclesState, modifier: Modifier, onPrimary: () -> Unit, onDrop: () -> Unit) {
    val v = linkVisual(state.link, state.deviceName)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column {
            Text("Summon Heracles", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium, color = OnNavy)
            Text(
                "Bluetooth Classic · pair the HC-06 collar in system settings first",
                color = OnNavyVariant, fontSize = 11.5.sp,
            )
        }

        // orb
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(FieldNavy)
                .border(1.dp, OutlineDim, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (state.link == LinkState.Connecting) {
                PulseRing(delayFraction = 0f, color = v.color)
                PulseRing(delayFraction = 0.5f, color = v.color)
            }
            Box(
                Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(v.color.copy(alpha = 0.08f))
                    .border(2.dp, v.color, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(v.icon, null, tint = v.color, modifier = Modifier.size(40.dp))
            }
            Column(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(v.title, color = v.color, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(v.subtitle, color = OnNavyVariant, fontFamily = PlexMono, fontSize = 10.5.sp)
            }
        }

        // actions
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val (label, icon) = primaryAction(state.link)
            Row(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Bronze)
                    .clickable(onClick = onPrimary),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                Icon(icon, null, tint = OnBronze, modifier = Modifier.size(19.dp))
                Text(label, color = OnBronze, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
            }
            Row(
                Modifier
                    .width(130.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineStick, RoundedCornerShape(16.dp))
                    .clickable(onClick = onDrop),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                Icon(Icons.Rounded.LinkOff, null, tint = OnNavyVariant, modifier = Modifier.size(18.dp))
                Text("Drop link", color = OnNavyVariant, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DevicesPanel(
    state: HeraclesState,
    modifier: Modifier,
    onRefresh: () -> Unit,
    onConnect: (PairedDevice) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("Paired collars", Modifier.weight(1f))
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onRefresh)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Refresh, null, tint = Bronze, modifier = Modifier.size(15.dp))
                Text("Refresh", color = Bronze, fontFamily = PlexMono, fontSize = 10.sp)
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.devices.isEmpty()) {
                HeraclesCard(padding = 14.dp) {
                    Text("No paired collars yet", color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "Pair the HC-06 module in Android's Bluetooth settings, then tap Refresh. " +
                            "Tapping Find collar grants the runtime permission it needs.",
                        color = OnNavyVariant, fontSize = 10.5.sp,
                    )
                }
            } else {
                for (d in state.devices) {
                    val isThis = state.deviceName == d.name && state.isLive
                    DeviceRow(d, isThis) { onConnect(d) }
                }
            }
        }

        FailsafeHint(state.link)
    }
}

@Composable
private fun DeviceRow(device: PairedDevice, linked: Boolean, onClick: () -> Unit) {
    val border = if (linked) BronzeContainer else OutlineDim
    val container = if (linked) Bronze.copy(alpha = 0.09f) else NavyContainer
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(FieldNavy),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Pets, null, tint = if (linked) Bronze else OnNavyVariant, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(device.name, color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            Text("${device.address} · ${if (linked) "linked" else "paired"}", color = OnNavyVariant, fontFamily = PlexMono, fontSize = 10.sp)
        }
        Text(if (linked) "open" else "tap", color = if (linked) Bronze else MutedBlueDim, fontFamily = PlexMono, fontSize = 11.sp)
    }
}

@Composable
private fun FailsafeHint(link: LinkState) {
    val (icon, title, body, tint, container, border) = when (link) {
        LinkState.Lost -> HintData(Icons.Rounded.Error, "Link lost", "Motors are held and the last command discarded. Reconnect to resume.", ErrorRose, ErrorContainerNavy, ErrorOutline)
        LinkState.Weak -> HintData(Icons.Rounded.Warning, "Weak link", "Below −80 dBm the drive stick is rate-limited to half speed.", Warn, NavyContainer, OutlineDim)
        else -> HintData(Icons.Rounded.Shield, "Failsafe armed", "If the link drops, Heracles halts within 200 ms and holds its stance.", Bronze, NavyContainer, OutlineDim)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Column {
            Text(title, color = tint, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
            Spacer(Modifier.height(2.dp))
            Text(body, color = OnNavyVariant, fontSize = 10.5.sp)
        }
    }
}

private data class HintData(
    val icon: ImageVector,
    val title: String,
    val body: String,
    val tint: Color,
    val container: Color,
    val border: Color,
)

@Composable
private fun PulseRing(delayFraction: Float, color: Color) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = androidx.compose.animation.core.LinearEasing)),
        label = "ring",
    )
    val p = (progress + delayFraction) % 1f
    Box(
        Modifier
            .size(150.dp)
            .scale(0.6f + p * 1.3f)
            .clip(CircleShape)
            .border(1.dp, color.copy(alpha = (1f - p) * 0.5f), CircleShape),
    )
}

private fun primaryAction(link: LinkState): Pair<String, ImageVector> = when (link) {
    LinkState.Idle -> "Find collar" to Icons.Rounded.BluetoothSearching
    LinkState.Connecting -> "Awakening…" to Icons.Rounded.Autorenew
    LinkState.Linked, LinkState.Weak -> "Connected" to Icons.Rounded.CheckCircle
    LinkState.Lost -> "Reconnect" to Icons.Rounded.Refresh
}
