package com.sem5.heraclesv1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.BtDevice
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.LinkState
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.components.Panel
import com.sem5.heraclesv1.ui.components.PillButton
import com.sem5.heraclesv1.ui.components.PrimaryAction
import com.sem5.heraclesv1.ui.components.SectionTitle
import com.sem5.heraclesv1.ui.components.TileLabel
import com.sem5.heraclesv1.ui.components.linkVisual
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeBorder
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.DisabledBlue
import com.sem5.heraclesv1.ui.theme.NavyBackground
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnBronzeContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineBlue
import com.sem5.heraclesv1.ui.theme.OutlineControl
import com.sem5.heraclesv1.ui.theme.OutlineVariantBlue

/**
 * Page 2 — the link and the paired collars.
 *
 * The handoff specs a live RSSI readout, a 40-sample history chart and per-device
 * signal bars. Those need Bluetooth LE; an HC-06 is Bluetooth Classic and cannot
 * report signal strength, latency or packet loss, so this page shows the facts
 * that are real (state, identity, uptime, profile) and explains the gap instead.
 */
@Composable
fun BluetoothPage(state: HeraclesState, onConnect: (BtDevice) -> Unit, onRefresh: () -> Unit) {
    Row(
        Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LinkColumn(state, onConnect, Modifier.weight(0.46f).fillMaxHeight())
        DevicesColumn(state, onConnect, onRefresh, Modifier.weight(0.54f).fillMaxHeight())
    }
}

@Composable
private fun LinkColumn(state: HeraclesState, onConnect: (BtDevice) -> Unit, modifier: Modifier) {
    val v = linkVisual(state.link)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Panel(border = v.border) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Icon(v.icon, null, tint = v.color, modifier = Modifier.size(20.dp))
                    Column(Modifier.weight(1f)) {
                        Text(v.title, color = v.color, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Mono(
                            (state.deviceName ?: "no collar") + " · " + (state.deviceAddress ?: "--:--:--:--:--:--"),
                            color = OnNavyVariant, fontSize = 10.sp, maxLines = 1,
                        )
                    }
                }
                state.lastError?.let {
                    Mono(it, color = com.sem5.heraclesv1.ui.theme.ErrorRose, fontSize = 10.sp, maxLines = 2)
                }
                // Why there is no signal readout here.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(NavyBackground)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Info, null, tint = OnNavyVariant, modifier = Modifier.size(16.dp))
                    Text(
                        "Signal strength, latency and packet loss need Bluetooth LE. " +
                            "Heracles uses an HC-06 on Bluetooth Classic, which cannot report them.",
                        color = OnNavyVariant, fontSize = 10.5.sp, lineHeight = 14.sp,
                    )
                }
            }
        }

        // three tiles that are actually true for an SPP link
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("Uptime", uptime(state), Modifier.weight(1f))
            StatTile("Profile", "SPP", Modifier.weight(1f))
            StatTile("Baud", "9600", Modifier.weight(1f))
        }

        Box(Modifier.weight(1f))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val lost = state.link == LinkState.Lost
            val connecting = state.link == LinkState.Connecting
            PrimaryAction(
                label = if (lost) "Connect" else if (connecting) "Connecting…" else "Connected",
                icon = if (lost) Icons.Rounded.BluetoothSearching
                else if (connecting) Icons.Rounded.Refresh else Icons.Rounded.CheckCircle,
                enabled = lost,
            ) {
                state.devices.firstOrNull { it.address == state.deviceAddress && it.supported }
                    ?.let(onConnect)
                    ?: state.devices.firstOrNull { it.supported }?.let(onConnect)
            }
            val shape = RoundedCornerShape(16.dp)
            Row(
                Modifier
                    .width(130.dp)
                    .height(48.dp)
                    .clip(shape)
                    .border(1.dp, OutlineBlue, shape)
                    .clickable { state.disconnect() },
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.LinkOff, null, tint = OnNavyVariant, modifier = Modifier.size(18.dp))
                Text("Disconnect", color = OnNavyVariant, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

private fun uptime(state: HeraclesState): String {
    if (!state.isLive) return "—"
    val m = state.uptimeSec / 60
    val s = state.uptimeSec % 60
    return m.toString() + ":" + s.toString().padStart(2, '0')
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier
            .clip(shape)
            .background(NavyContainer)
            .border(1.dp, OutlineVariantBlue, shape)
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        TileLabel(label)
        Box(Modifier.height(3.dp))
        Mono(value, color = OnNavy, fontSize = 15.sp)
    }
}

@Composable
private fun DevicesColumn(
    state: HeraclesState,
    onConnect: (BtDevice) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionTitle("Paired collars")
                Box(Modifier.height(2.dp))
                Mono(
                    if (state.devices.isEmpty()) "none paired yet"
                    else state.devices.size.toString() + " paired · Bluetooth Classic",
                    color = OnNavyVariant, fontSize = 10.5.sp,
                )
            }
            PillButton(
                label = "Refresh",
                icon = Icons.Rounded.Refresh,
                onClick = onRefresh,
                container = BronzeContainer,
                border = BronzeBorder,
                content = OnBronzeContainer,
            )
        }

        if (state.devices.isEmpty()) {
            Panel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("No paired devices", color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                    Box(Modifier.height(4.dp))
                    Text(
                        "Pair the HC-06 collar in Android Bluetooth settings, then tap Refresh. " +
                            "Bluetooth Classic only lists devices that are already paired.",
                        color = OnNavyVariant, fontSize = 10.5.sp, lineHeight = 14.sp,
                    )
                }
            }
        } else {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                items(state.devices, key = { it.address }) { device ->
                    DeviceRow(device, state, onConnect)
                }
            }
        }
    }
}

@Composable
private fun DeviceRow(device: BtDevice, state: HeraclesState, onConnect: (BtDevice) -> Unit) {
    val connected = state.isLive && state.deviceAddress == device.address
    val connecting = state.pendingAddress == device.address
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .alpha(if (device.supported) 1f else 0.6f)
            .clip(shape)
            .background(if (connected) Bronze.copy(alpha = 0.09f) else NavyContainer)
            .border(1.dp, if (connected || connecting) BronzeBorder else OutlineVariantBlue, shape)
            .padding(start = 12.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(NavyBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (device.supported) Icons.Rounded.Pets else Icons.Rounded.Block,
                null,
                tint = if (connected || connecting) Bronze else if (device.supported) OnNavyVariant else DisabledBlue,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                device.name, color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Mono(
                device.address + " · " + when {
                    connected -> "connected"
                    connecting -> "connecting…"
                    device.supported -> "paired"
                    else -> "not a collar"
                },
                color = OnNavyVariant, fontSize = 10.sp, maxLines = 1,
            )
        }
        ConnectButton(device, connected, connecting) { onConnect(device) }
    }
}

@Composable
private fun ConnectButton(device: BtDevice, connected: Boolean, connecting: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val label: String
    val icon = when {
        connected -> { label = "Connected"; Icons.Rounded.Check }
        connecting -> { label = "Connecting"; Icons.Rounded.Refresh }
        device.supported -> { label = "Connect"; Icons.Rounded.Link }
        else -> { label = "Unsupported"; Icons.Rounded.Block }
    }
    val filled = device.supported && !connected && !connecting
    val contentColor: Color = when {
        connected || connecting -> Bronze
        device.supported -> OnBronze
        else -> DisabledBlue
    }
    Row(
        Modifier
            .width(112.dp)
            .height(36.dp)
            .clip(shape)
            .background(if (filled) Bronze else Color.Transparent)
            .border(1.dp, if (connected || connecting) BronzeBorder else if (filled) Bronze else OutlineControl, shape)
            .clickable(enabled = device.supported && !connected && !connecting, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = contentColor, modifier = Modifier.size(16.dp))
        Text(label, color = contentColor, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, maxLines = 1)
    }
}
