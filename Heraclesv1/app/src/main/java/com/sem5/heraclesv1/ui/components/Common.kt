package com.sem5.heraclesv1.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.LinkState
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.ChipLinkedBg
import com.sem5.heraclesv1.ui.theme.ErrorBorder
import com.sem5.heraclesv1.ui.theme.ErrorContainerNavy
import com.sem5.heraclesv1.ui.theme.ErrorRose
import com.sem5.heraclesv1.ui.theme.NavyContainer
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineBlue
import com.sem5.heraclesv1.ui.theme.OutlineControl
import com.sem5.heraclesv1.ui.theme.OutlineVariantBlue
import com.sem5.heraclesv1.ui.theme.PlexMono

/** Tabular numeric / label text (IBM Plex Mono). */
@Composable
fun Mono(
    text: String,
    color: Color = OnNavyVariant,
    fontSize: TextUnit = 10.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    maxLines: Int = 1,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = PlexMono,
        letterSpacing = letterSpacing,
        maxLines = maxLines,
        modifier = modifier,
    )
}

/** How each link state is drawn, straight from the handoff state table. */
data class LinkVisual(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val container: Color,
    val border: Color,
)

fun linkVisual(link: LinkState): LinkVisual = when (link) {
    LinkState.Linked -> LinkVisual(
        "Connected", Icons.Rounded.BluetoothConnected, Bronze, ChipLinkedBg, com.sem5.heraclesv1.ui.theme.BronzeContainer,
    )
    LinkState.Connecting -> LinkVisual(
        "Connecting…", Icons.Rounded.BluetoothSearching, Bronze, ChipLinkedBg, OutlineBlue,
    )
    LinkState.Lost -> LinkVisual(
        "Not connected", Icons.Rounded.BluetoothDisabled, ErrorRose, ErrorContainerNavy, ErrorBorder,
    )
}

@Suppress("unused")
val BluetoothPlainIcon: ImageVector = Icons.Rounded.Bluetooth

/** Rounded surface panel (radius 18, surfaceContainer, hairline outline). */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    container: Color = NavyContainer,
    border: Color = OutlineVariantBlue,
    radius: Dp = 18.dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(modifier.clip(shape).background(container).border(1.dp, border, shape)) { content() }
}

/** Pill button used for Scan / Stop / Reconnect style actions. */
@Composable
fun PillButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    container: Color = Color.Transparent,
    border: Color = OutlineBlue,
    content: Color = OnNavyVariant,
    fontSize: TextUnit = 12.sp,
) {
    val shape = RoundedCornerShape(height / 2)
    Row(
        modifier
            .height(height)
            .clip(shape)
            .background(container)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, tint = content, modifier = Modifier.size(18.dp))
        Text(label, color = content, fontWeight = FontWeight.SemiBold, fontSize = fontSize)
    }
}

/** Filled 48dp primary action (bronze) used on the Bluetooth page. */
@Composable
fun RowScope.PrimaryAction(label: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .weight(1f)
            .height(48.dp)
            .clip(shape)
            .background(if (enabled) Bronze else NavyContainer)
            .then(if (enabled) Modifier else Modifier.border(1.dp, OutlineControl, shape))
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon, null,
            tint = if (enabled) com.sem5.heraclesv1.ui.theme.OnBronze else OnNavyVariant,
            modifier = Modifier.size(19.dp),
        )
        Box(Modifier.size(7.dp))
        Text(
            label,
            color = if (enabled) com.sem5.heraclesv1.ui.theme.OnBronze else OnNavyVariant,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
    }
}

/** Small uppercase caption above a value (stat tiles). */
@Composable
fun TileLabel(text: String) {
    Text(
        text = text.uppercase(),
        color = OnNavyVariant,
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.08.em,
    )
}

/** Thin progress bar used on trick cards. */
@Composable
fun TrickProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(2.dp)
    Box(modifier.fillMaxWidth().height(3.dp).clip(shape).background(OutlineVariantBlue)) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(3.dp)
                .clip(shape)
                .background(Bronze),
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        color = OnNavy,
        fontFamily = com.sem5.heraclesv1.ui.theme.Cinzel,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
    )
}

