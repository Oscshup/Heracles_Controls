package com.sem5.heraclesv1.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.ui.screens.ControlScreen
import com.sem5.heraclesv1.ui.screens.LaboursScreen
import com.sem5.heraclesv1.ui.screens.LinkScreen
import com.sem5.heraclesv1.ui.screens.StatusScreen
import com.sem5.heraclesv1.ui.screens.TuneScreen
import com.sem5.heraclesv1.ui.theme.Bronze
import com.sem5.heraclesv1.ui.theme.NavySurface
import com.sem5.heraclesv1.ui.theme.OnBronze
import com.sem5.heraclesv1.ui.theme.OnNavy
import com.sem5.heraclesv1.ui.theme.OnNavyVariant

private enum class Dest(val label: String, val icon: ImageVector) {
    Control("Control", Icons.Rounded.SportsEsports),
    Status("Status", Icons.Rounded.MonitorHeart),
    Labours("Labours", Icons.Rounded.MilitaryTech),
    Link("Link", Icons.Rounded.Bluetooth),
    Tune("Tune", Icons.Rounded.Tune),
}

@Composable
fun HeraclesApp(state: HeraclesState, ensureBluetooth: (onReady: () -> Unit) -> Unit) {
    var dest by rememberSaveable { mutableStateOf(Dest.Control) }

    // Drive the simulated vitals for the lifetime of the app.
    LaunchedEffect(Unit) { state.runTelemetry() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Row(Modifier.fillMaxSize().safeDrawingPadding()) {
            NavigationRail(
                containerColor = NavySurface,
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                Spacer(Modifier.height(6.dp))
                for (d in Dest.entries) {
                    NavigationRailItem(
                        selected = dest == d,
                        onClick = { dest = d },
                        icon = { Icon(d.icon, d.label) },
                        label = { Text(d.label, fontSize = 10.sp) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = OnBronze,
                            indicatorColor = Bronze,
                            selectedTextColor = OnNavy,
                            unselectedIconColor = OnNavyVariant,
                            unselectedTextColor = OnNavyVariant,
                        ),
                    )
                }
            }

            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (dest) {
                    Dest.Control -> ControlScreen(state) { dest = Dest.Link }
                    Dest.Status -> StatusScreen(state)
                    Dest.Labours -> LaboursScreen(state)
                    Dest.Link -> LinkScreen(state, ensureBluetooth)
                    Dest.Tune -> TuneScreen(state)
                }
            }
        }
    }
}
