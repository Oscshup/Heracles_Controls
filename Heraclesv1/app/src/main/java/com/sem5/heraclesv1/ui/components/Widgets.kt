package com.sem5.heraclesv1.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.Gait
import com.sem5.heraclesv1.control.LinkState
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.BronzeContainer
import com.sem5.heraclesv1.ui.theme.ErrorContainerNavy
import com.sem5.heraclesv1.ui.theme.ErrorOutline
import com.sem5.heraclesv1.ui.theme.ErrorRose
import com.sem5.heraclesv1.ui.theme.FieldNavy
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineDim
import com.sem5.heraclesv1.ui.theme.OutlineStick
import com.sem5.heraclesv1.ui.theme.PlexMono
import com.sem5.heraclesv1.ui.theme.Warn

/** Uppercase mono-ish caption used above every section. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = OnNavyVariant,
        letterSpacing = 0.18.em,
        modifier = modifier,
    )
}

/** Tabular numeric text (IBM Plex Mono). */
@Composable
fun Mono(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    modifier: Modifier = Modifier,
) {
    Text(text = text, color = color, fontSize = fontSize, fontWeight = fontWeight, fontFamily = PlexMono, modifier = modifier)
}

/** 5-bar signal meter. */
@Composable
fun SignalBars(level: Int, activeColor: Color, modifier: Modifier = Modifier, barWidth: Dp = 6.dp) {
    Row(modifier, verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (n in 1..5) {
            Box(
                Modifier
                    .width(barWidth)
                    .height((4 + n * 2).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (n <= level) activeColor else OutlineDim),
            )
        }
    }
}

/** Rounded surface panel that matches the design's cards. */
@Composable
fun HeraclesCard(
    modifier: Modifier = Modifier,
    container: Color = NavyContainer,
    border: Color = OutlineDim,
    shape: Shape = RoundedCornerShape(20.dp),
    padding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .padding(padding),
        content = content,
    )
}

/** Segmented gait picker (Stand / Walk / Trot / Bound). */
@Composable
fun GaitSelector(selected: Gait, modifier: Modifier = Modifier, onSelect: (Gait) -> Unit) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(FieldNavy)
            .border(1.dp, OutlineStick, RoundedCornerShape(50))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for (g in Gait.entries) {
            val sel = g == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (sel) Bronze else Color.Transparent)
                    .clickable { onSelect(g) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    g.label,
                    color = if (sel) OnBronze else OnNavyVariant,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

// ── link-state → visual mapping (shared by every screen) ───────────
data class LinkVisual(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val container: Color,
    val border: Color,
)

fun linkVisual(link: LinkState, deviceName: String?): LinkVisual = when (link) {
    LinkState.Idle -> LinkVisual(
        "Not connected", "Heracles is asleep — open Link", Icons.Rounded.BluetoothDisabled,
        OnNavyVariant, NavyContainer, OutlineDim,
    )
    LinkState.Connecting -> LinkVisual(
        "Awakening…", "Negotiating the collar link", Icons.Rounded.Autorenew,
        Bronze, Color(0xFF151E33), BronzeContainer,
    )
    LinkState.Linked -> LinkVisual(
        "Linked", "${deviceName ?: "HERACLES"} · channel open", Icons.Rounded.BluetoothConnected,
        Bronze, Color(0xFF1B2338), BronzeContainer,
    )
    LinkState.Weak -> LinkVisual(
        "Link weak", "Signal fading — move closer", Icons.Rounded.SignalCellularAlt,
        Warn, Color(0xFF1D2436), Color(0xFF5C4A25),
    )
    LinkState.Lost -> LinkVisual(
        "Link lost", "Heracles stopped and holds stance", Icons.Rounded.LinkOff,
        ErrorRose, ErrorContainerNavy, ErrorOutline,
    )
}

fun signalLevel(link: LinkState, rssi: Int): Int = when (link) {
    LinkState.Weak -> 2
    LinkState.Linked -> ((rssi + 95) / 11).coerceIn(1, 5)
    else -> 0
}

fun rssiText(link: LinkState, rssi: Int): String =
    if (link == LinkState.Linked || link == LinkState.Weak) "$rssi dBm" else "—"
