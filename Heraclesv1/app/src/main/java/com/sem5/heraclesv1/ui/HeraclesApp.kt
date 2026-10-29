package com.sem5.heraclesv1.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.BtDevice
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.control.Page
import com.sem5.heraclesv1.control.Tricks
import com.sem5.heraclesv1.ui.components.HeraclesTopBar
import com.sem5.heraclesv1.ui.components.Mono
import com.sem5.heraclesv1.ui.components.SectionTitle
import com.sem5.heraclesv1.ui.components.linkVisual
import com.sem5.heraclesv1.ui.screens.BluetoothPage
import com.sem5.heraclesv1.ui.screens.ControllerPage
import com.sem5.heraclesv1.ui.screens.LostBanner
import com.sem5.heraclesv1.ui.screens.TrickCard
import com.sem5.heraclesv1.ui.screens.TricksPage
import com.sem5.heraclesv1.ui.screens.runStatus
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.Cinzel
import com.sem5.heraclesv1.ui.theme.DisabledBlue
import com.sem5.heraclesv1.ui.theme.NavyBackground
import com.sem5.heraclesv1.ui.theme.NavyContainerHigh
import com.sem5.heraclesv1.ui.theme.NavySheet
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant
import com.sem5.heraclesv1.ui.theme.OutlineBlue
import com.sem5.heraclesv1.ui.theme.OutlineVariantBlue
import com.sem5.heraclesv1.ui.theme.ScrimNavy
import kotlinx.coroutines.launch

@Composable
fun HeraclesApp(state: HeraclesState, ensureBluetooth: (onReady: () -> Unit) -> Unit) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // background loops
    LaunchedEffect(Unit) { state.runYawLoop() }
    LaunchedEffect(Unit) { state.runUptimeLoop() }
    LaunchedEffect(Unit) { state.runTrickProgress() }

    val connect: (BtDevice) -> Unit = { device -> ensureBluetooth { state.connect(device) } }
    val refresh: () -> Unit = { ensureBluetooth { state.refreshDevices() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HeraclesDrawer(state) { page ->
                state.go(page)
                scope.launch { drawerState.close() }
            }
        },
    ) {
        Surface(
            Modifier.fillMaxSize(),
            color = NavyBackground,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(NavyContainerHigh.copy(alpha = 0.55f), NavyBackground),
                            radius = 1400f,
                        )
                    )
            ) {
                Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                    HeraclesTopBar(
                        state = state,
                        onMenu = { scope.launch { drawerState.open() } },
                        onBluetooth = { state.go(Page.Bluetooth) },
                    )
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (state.page) {
                            Page.Controller -> ControllerPage(state)
                            Page.Bluetooth -> BluetoothPage(state, connect, refresh)
                            Page.Tricks -> TricksPage(state)
                        }
                        if (state.page == Page.Controller && !state.isLive) {
                            Box(Modifier.align(Alignment.TopCenter).padding(top = 16.dp)) {
                                LostBanner(state) { ensureBluetooth { state.reconnect() } }
                            }
                        }
                    }
                }

                if (state.tricksSheetOpen) {
                    TricksSheet(state) { state.closeTricksSheet() }
                }
            }
        }
    }
}

/** Fixed 258dp quick sheet with the first six tricks. */
@Composable
private fun TricksSheet(state: HeraclesState, onClose: () -> Unit) {
    // 258dp is the design height; cap it on short screens so it never swallows the page.
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val sheetHeight = minOf(258.dp, screenHeight * 0.62f)
    Box(
        Modifier
            .fillMaxSize()
            .background(ScrimNavy)
            .clickable(indication = null, interactionSource = remember0()) { onClose() },
    ) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeight)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(NavySheet)
                .clickable(indication = null, interactionSource = remember0()) { }
                .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(OutlineBlue),
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Tricks")
                Box(Modifier.width(10.dp))
                Mono(runStatus(state), color = OnNavyVariant, fontSize = 11.sp)
                Box(Modifier.weight(1f))
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(20.dp)).clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = OnNavyVariant, modifier = Modifier.size(20.dp))
                }
            }
            Row(
                Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Tricks.take(6).forEach { trick ->
                    TrickCard(trick, state, Modifier.weight(1f).fillMaxSize(), iconSize = 26)
                }
            }
        }
    }
}

@Composable
private fun remember0() = androidx.compose.runtime.remember { MutableInteractionSource() }

@Composable
private fun HeraclesDrawer(state: HeraclesState, onSelect: (Page) -> Unit) {
    ModalDrawerSheet(
        modifier = Modifier.width(280.dp),
        drawerContainerColor = NavySheet,
        drawerContentColor = OnNavy,
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 16.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "HERACLES",
                    color = Bronze,
                    fontFamily = Cinzel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 0.1.em,
                    modifier = Modifier.weight(1f),
                )
            }
            val v = linkVisual(state.link)
            DrawerItem(
                "Controller", "walk & turn", Icons.Rounded.SportsEsports,
                state.page == Page.Controller,
            ) { onSelect(Page.Controller) }
            DrawerItem(
                "Bluetooth", v.title + (state.deviceName?.let { " · " + it } ?: ""), Icons.Rounded.Bluetooth,
                state.page == Page.Bluetooth,
            ) { onSelect(Page.Bluetooth) }
            DrawerItem(
                "Tricks", Tricks.size.toString() + " tricks", Icons.Rounded.MilitaryTech,
                state.page == Page.Tricks,
            ) { onSelect(Page.Tricks) }
            Box(Modifier.weight(1f))
            Mono("fw 2.4.1 · app 1.0", color = DisabledBlue, fontSize = 10.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun DrawerItem(
    name: String,
    sub: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(if (selected) Bronze.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = if (selected) Bronze else OnNavyVariant, modifier = Modifier.size(22.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                color = if (selected) Bronze else OnNavy,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1,
            )
            Mono(sub, color = OnNavyVariant, fontSize = 10.sp, maxLines = 1)
        }
    }
}
