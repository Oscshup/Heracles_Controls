package com.sem5.heraclesv1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Fence
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.Gait
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.ui.components.HeraclesCard
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.components.SectionLabel
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.FieldNavy
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnBronzeContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineDim
import com.sem5.heraclesv1.ui.theme.OutlineStick
import java.util.Locale
import kotlin.math.roundToInt

/** Design 1g — settings switches, live calibration sliders, and a demo-data toggle. Both columns scroll. */
@Composable
fun TuneScreen(state: HeraclesState) {
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // ── robot switches + app settings ──
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Tune", style = MaterialTheme.typography.titleLarge, color = OnNavy)
            Switches.forEachIndexed { i, s ->
                SwitchRow(s.name, s.sub, s.icon, state.switches[i]) { state.toggleSwitch(i) }
            }
            Spacer(Modifier.height(4.dp))
            SectionLabel("App")
            SwitchRow(
                "Demo data",
                "simulate the battery / signal / thermals the HC-06 can't report",
                Icons.Rounded.Insights,
                state.demo,
            ) { state.demo = !state.demo }
        }

        // ── calibration ──
        Column(
            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Calibration", style = MaterialTheme.typography.titleLarge, color = OnNavy)

            HeraclesCard(padding = 13.dp) {
                SliderRow(
                    label = "Max speed",
                    value = String.format(Locale.US, "%.1f m/s", state.maxSpeed * 2.4f),
                    position = state.maxSpeed,
                    range = 0.2f..1f,
                    onChange = { state.maxSpeed = it },
                )
                Spacer(Modifier.height(10.dp))
                SliderRow(
                    label = "Stick deadzone",
                    value = "${(state.deadzone * 100).roundToInt()}%",
                    position = state.deadzone,
                    range = 0f..0.30f,
                    onChange = { state.deadzone = it },
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton(
                    label = if (state.calibrated) "IMU calibrated" else "Calibrate IMU",
                    icon = if (state.calibrated) Icons.Rounded.CheckCircle else Icons.Rounded.CompassCalibration,
                    modifier = Modifier.weight(1f),
                    container = BronzeContainer,
                    content = OnBronzeContainer,
                ) { state.toggleCalibrated() }
                PillButton(
                    label = "Reset stance",
                    icon = Icons.Rounded.RestartAlt,
                    modifier = Modifier.weight(1f),
                    outlined = true,
                ) { state.selectGait(Gait.Stand) }
            }

            // firmware
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyContainer)
                    .border(1.dp, OutlineDim, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Icon(Icons.Rounded.SystemUpdate, null, tint = Bronze, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f)) {
                    Text("Firmware 2.4.1", color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("2.5.0 available — 8.4 MB over the collar link", color = OnNavyVariant, fontSize = 10.5.sp)
                }
                Text("Update", color = Bronze, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
            }
        }
    }
}

@Composable
private fun SwitchRow(name: String, sub: String, icon: ImageVector, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NavyContainer)
            .border(1.dp, OutlineDim, RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Icon(icon, null, tint = OnNavyVariant, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            Text(sub, color = OnNavyVariant, fontSize = 10.5.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnBronze,
                checkedTrackColor = Bronze,
                checkedBorderColor = Bronze,
                uncheckedThumbColor = OnNavyVariant,
                uncheckedTrackColor = FieldNavy,
                uncheckedBorderColor = OutlineStick,
            ),
        )
    }
}

@Composable
private fun SliderRow(label: String, value: String, position: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = OnNavy, fontWeight = FontWeight.Medium, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Mono(value, color = Bronze, fontSize = 12.sp)
        }
        Slider(
            value = position,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Bronze,
                activeTrackColor = Bronze,
                inactiveTrackColor = OutlineDim,
            ),
        )
    }
}

@Composable
private fun PillButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    container: Color = BronzeContainer,
    content: Color = OnBronzeContainer,
    outlined: Boolean = false,
    onClick: () -> Unit,
) {
    val base = if (outlined) Modifier.border(1.dp, OutlineStick, RoundedCornerShape(16.dp)) else Modifier.background(container)
    Row(
        modifier
            .height(46.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(base)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Spacer(Modifier.weight(1f))
        Icon(icon, null, tint = if (outlined) OnNavyVariant else content, modifier = Modifier.size(19.dp))
        Text(label, color = if (outlined) OnNavyVariant else content, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
        Spacer(Modifier.weight(1f))
    }
}

private data class SettingDef(val name: String, val sub: String, val icon: ImageVector)

private val Switches = listOf(
    SettingDef("Geo-fence", "halt at the garden boundary", Icons.Rounded.Fence),
    SettingDef("Voice commands", "wake word “Heracles”", Icons.Rounded.Mic),
    SettingDef("Obstacle stop", "ultrasonic + bumper", Icons.Rounded.Sensors),
    SettingDef("Haptics", "stick feedback on contact", Icons.Rounded.Vibration),
)
