package com.sem5.heraclesv1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.Trick
import com.sem5.heraclesv1.control.Tricks
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.components.PillButton
import com.sem5.heraclesv1.ui.components.SectionTitle
import com.sem5.heraclesv1.ui.components.TrickProgressBar
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineVariantBlue
import kotlin.math.roundToInt

/** Page 3 — the full 15-trick grid. */
@Composable
fun TricksPage(state: HeraclesState) {
    Column(
        Modifier.fillMaxSize().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionTitle("All tricks")
                Box(Modifier.height(2.dp))
                Mono(runStatus(state), color = OnNavyVariant, fontSize = 10.5.sp)
            }
            PillButton("Stop", Icons.Rounded.Stop, onClick = { state.stopTrick() })
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(Tricks, key = { it.index }) { trick ->
                TrickCard(trick, state, Modifier.height(104.dp))
            }
        }
    }
}

fun runStatus(state: HeraclesState): String {
    val name = state.runningTrickName ?: return "tap to perform"
    return if (state.trickRunning) {
        name + " running " + (state.trickProgress * 100).roundToInt() + "%"
    } else {
        name + " done"
    }
}

@Composable
fun TrickCard(trick: Trick, state: HeraclesState, modifier: Modifier = Modifier, iconSize: Int = 24) {
    val running = state.runningTrick == trick.index && state.trickRunning
    val isPosture = trick.posture != null && trick.posture == state.posture
    val shape = RoundedCornerShape(18.dp)
    val enabled = state.isLive
    Column(
        modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(if (running) Bronze.copy(alpha = 0.1f) else NavyContainer)
            .border(1.dp, if (running) Bronze else if (isPosture) BronzeContainer else OutlineVariantBlue, shape)
            .clickable(enabled = enabled) { state.runTrick(trick) }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            trick.icon, null,
            tint = if (running || isPosture) Bronze else OnNavyVariant,
            modifier = Modifier.size(iconSize.dp),
        )
        Box(Modifier.weight(1f))
        Text(trick.name, color = OnNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
        Text(trick.sub, color = OnNavyVariant, fontSize = 10.sp, maxLines = 1)
        TrickProgressBar(if (state.runningTrick == trick.index) state.trickProgress else 0f)
    }
}
