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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.MutedBlueDim
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineDim

/** The basic postures Heracles can hold. Tap to send the command to the collar. */
@Composable
fun LaboursScreen(state: HeraclesState) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text("Postures", style = MaterialTheme.typography.titleLarge, color = OnNavy)
            Text("core stances — tap to send to the collar", color = OnNavyVariant, fontSize = 11.sp)
        }

        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Postures.forEach { p ->
                PostureCard(
                    posture = p,
                    selected = state.lastPosture == p.name,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) { state.posture(p.name, p.cmd) }
            }
        }

        // connection footer
        val live = state.isLive
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NavyContainer)
                .border(1.dp, OutlineDim, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                if (live) Icons.Rounded.CheckCircle else Icons.Rounded.BluetoothDisabled,
                null,
                tint = if (live) Bronze else OnNavyVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                if (live) "Sending to ${state.deviceName ?: "collar"}" else "Not connected — postures won't reach Heracles",
                color = if (live) OnNavy else OnNavyVariant,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            state.lastPosture?.let { Mono("last · $it", color = MutedBlueDim, fontSize = 10.sp) }
        }
    }
}

@Composable
private fun PostureCard(posture: Posture, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val accent = if (selected) Bronze else OnNavyVariant
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Bronze.copy(alpha = 0.09f) else NavyContainer)
            .border(1.dp, if (selected) BronzeContainer else OutlineDim, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(posture.icon, null, tint = accent, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(12.dp))
        Text(posture.name, color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Mono("sends <${posture.cmd}>", color = MutedBlueDim, fontSize = 10.sp)
    }
}

private data class Posture(val name: String, val cmd: Char, val icon: ImageVector)

// Stand/Lay down are the firmware's existing S/D. Sit/Rest use new chars — map
// them on the robot, or point them back at 'D' here.
private val Postures = listOf(
    Posture("Stand", 'S', Icons.Rounded.AccessibilityNew),
    Posture("Sit", 'T', Icons.Rounded.Chair),
    Posture("Lay down", 'D', Icons.Rounded.Bed),
    Posture("Rest", 'Z', Icons.Rounded.Bedtime),
)
