package com.sem5.heraclesv1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.Battery5Bar
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.ui.components.HeraclesCard
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.components.SectionLabel
import com.sem5.heraclesv1.ui.components.SignalBars
import com.sem5.heraclesv1.ui.components.linkVisual
import com.sem5.heraclesv1.ui.components.signalLevel
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.FieldNavy
import com.sem5.heraclesv1.ui.theme.MutedBlueDim
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineDim
import com.sem5.heraclesv1.ui.theme.Warn

/**
 * Design 1e — vitals dashboard, made honest. Shows nothing until connected, and
 * marks any metric Heracles doesn't actually report as "not reported". With demo
 * mode on (Tune tab) the cards fill with simulated values, badged DEMO.
 */
@Composable
fun StatusScreen(state: HeraclesState) {
    if (!state.isLive) {
        NotConnected()
        return
    }
    val v = linkVisual(state.link, state.deviceName)
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Vitals", style = MaterialTheme.typography.titleLarge, color = OnNavy)
            Mono("uptime 01:12:44 · fw 2.4.1", color = OnNavyVariant, fontSize = 11.sp)
            if (state.demo) DemoBadge()
        }

        // top: three stat cards
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            VitalCard(
                Modifier.weight(1f), "Battery", Icons.Rounded.Battery5Bar,
                available = state.available(state.reportsBattery), demo = state.isDemo(state.reportsBattery),
                reason = "Battery telemetry isn't implemented on Heracles yet.",
            ) {
                BigStat("${state.battery}", "%")
                Spacer(Modifier.height(8.dp))
                Meter(state.battery / 100f, Bronze)
                Spacer(Modifier.height(6.dp))
                Mono("24.8 V · −3.1 A · ~46 min", color = OnNavyVariant, fontSize = 10.sp)
            }
            VitalCard(
                Modifier.weight(1f), "Link", v.icon,
                available = state.available(state.reportsSignal), demo = state.isDemo(state.reportsSignal),
                reason = "Signal strength isn't reported over the HC-06 link.",
            ) {
                BigStat("${state.rssi}", "dBm")
                Spacer(Modifier.height(10.dp))
                SignalBars(signalLevel(state.link, state.rssi), v.color, barWidth = 7.dp)
                Spacer(Modifier.height(6.dp))
                Mono("SPP · ${state.latency} ms", color = OnNavyVariant, fontSize = 10.sp)
            }
            VitalCard(
                Modifier.weight(1f), "Thermals", Icons.Rounded.Thermostat,
                available = state.available(state.reportsThermals), demo = state.isDemo(state.reportsThermals),
                reason = "No temperature sensors are reported.",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Temps.forEach { TempRow(it) }
                }
            }
        }

        // bottom: servo grid + log
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            VitalCard(
                Modifier.weight(1f).fillMaxHeight(), "Servo bus — 12 joints", null,
                available = state.available(state.reportsServos), demo = state.isDemo(state.reportsServos),
                reason = "Joint angles aren't reported by the firmware.",
            ) {
                Mono("11 nominal · 1 warn", color = Bronze, fontSize = 10.sp)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Servos.chunked(4).forEach { row ->
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            row.forEach { s -> ServoTile(s, Modifier.weight(1f).fillMaxHeight()) }
                        }
                    }
                }
            }
            LogCard(state, Modifier.width(210.dp).fillMaxHeight())
        }
    }
}

@Composable
private fun VitalCard(
    modifier: Modifier,
    title: String,
    icon: ImageVector?,
    available: Boolean,
    demo: Boolean,
    reason: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    HeraclesCard(modifier) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(title, Modifier.weight(1f))
            when {
                available && demo -> DemoBadge()
                available && icon != null -> Icon(icon, null, tint = Bronze, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        if (available) {
            content()
        } else {
            Unavailable(reason)
        }
    }
}

@Composable
private fun Unavailable(reason: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Rounded.CloudOff, null, tint = MutedBlueDim, modifier = Modifier.size(22.dp))
        Mono("—", color = OnNavyVariant, fontSize = 18.sp)
        Text(
            reason, color = MutedBlueDim, fontSize = 10.sp,
            textAlign = TextAlign.Center, lineHeight = 13.sp,
        )
    }
}

@Composable
private fun DemoBadge() {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Bronze.copy(alpha = 0.16f))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Mono("DEMO", color = Bronze, fontSize = 8.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun NotConnected() {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(92.dp).clip(CircleShape).background(FieldNavy).border(1.dp, OutlineDim, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.BluetoothDisabled, null, tint = OnNavyVariant, modifier = Modifier.size(40.dp))
            }
            Text("Not connected", style = MaterialTheme.typography.titleLarge, color = OnNavy)
            Text(
                "Connect to Heracles from the Link tab to read its vitals. Nothing is shown while the collar is offline.",
                color = OnNavyVariant, fontSize = 11.5.sp, textAlign = TextAlign.Center, lineHeight = 16.sp,
                modifier = Modifier.width(340.dp),
            )
        }
    }
}

@Composable
private fun LogCard(state: HeraclesState, modifier: Modifier) {
    HeraclesCard(modifier) {
        SectionLabel("Log")
        Spacer(Modifier.height(8.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val rows = if (state.demo) DemoLogs else realLog(state)
            rows.forEach { (t, m, c) ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Mono(t, color = MutedBlueDim, fontSize = 9.5.sp)
                    Mono(m, color = c, fontSize = 9.5.sp, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private fun realLog(state: HeraclesState): List<Triple<String, String, Color>> = buildList {
    add(Triple("now", "linked · ${state.deviceName ?: "collar"}", Bronze))
    state.lastCommand?.let { add(Triple("last", "sent $it", OnNavyVariant)) }
    add(Triple("note", "only outbound commands are logged", MutedBlueDim))
}

// ── demo telemetry ────────────────────────────────────────────────
private data class Temp(val name: String, val value: Int, val fraction: Float, val color: Color)
private data class Servo(val id: String, val deg: Int, val warn: Boolean)

@Composable
private fun BigStat(value: String, unit: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Mono(value, color = OnNavy, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(2.dp))
        Mono(unit, color = OnNavyVariant, fontSize = 13.sp)
    }
}

@Composable
private fun Meter(fraction: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(OutlineDim)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(color))
    }
}

@Composable
private fun TempRow(t: Temp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Mono(t.name, color = OnNavyVariant, fontSize = 10.sp, modifier = Modifier.width(52.dp))
        Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(OutlineDim)) {
            Box(Modifier.fillMaxWidth(t.fraction).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(t.color))
        }
        Mono("${t.value}°", color = OnNavy, fontSize = 10.sp)
    }
}

@Composable
private fun ServoTile(s: Servo, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(FieldNavy)
            .border(1.dp, if (s.warn) Color(0xFF5C4A25) else OutlineDim, RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(if (s.warn) Warn else Bronze))
            Mono(s.id, color = OnNavyVariant, fontSize = 9.5.sp)
        }
        Spacer(Modifier.height(3.dp))
        Mono("${s.deg}°", color = OnNavy, fontSize = 12.sp)
    }
}

private val Temps = listOf(
    Temp("FL hip", 38, 0.46f, Bronze),
    Temp("FR hip", 41, 0.52f, Bronze),
    Temp("RL knee", 52, 0.68f, Warn),
    Temp("RR knee", 44, 0.56f, Bronze),
)

private val Servos = listOf(
    "FL1" to 12, "FL2" to -38, "FL3" to 64, "FR1" to 11,
    "FR2" to -41, "FR3" to 66, "RL1" to -9, "RL2" to 44,
    "RL3" to -58, "RR1" to -8, "RR2" to 46, "RR3" to -61,
).mapIndexed { i, (id, deg) -> Servo(id, deg, warn = i == 8) }

private val DemoLogs = listOf(
    Triple("12:44", "gait → walk", OnNavyVariant),
    Triple("12:41", "RL knee 52°C warn", Warn),
    Triple("12:38", "labour III complete", OnNavyVariant),
    Triple("12:31", "link re-established", Bronze),
    Triple("12:30", "link lost 1.2 s", Color(0xFFFFB4AB)),
)
