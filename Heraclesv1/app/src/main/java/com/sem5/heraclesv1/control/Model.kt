package com.sem5.heraclesv1.control

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AirlineSeatFlat
import androidx.compose.material.icons.rounded.AirlineSeatFlatAngled
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BackHand
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.ui.graphics.vector.ImageVector

enum class Page { Controller, Bluetooth, Tricks }

enum class LinkState { Connecting, Linked, Lost }

enum class Posture(val label: String) {
    Stand("STANDING"),
    Sit("SITTING"),
    Lie("LYING DOWN"),
    Rest("RESTING · MOTORS OFF"),
}

/**
 * A trick is one single-char command on the HC-06 link.
 *
 * `S` (stand) and `D` (lie down) are the only chars the current firmware handles.
 * The rest are reserved here so the app has a complete protocol — add matching
 * cases in `heracles_v1_bluetooth.ino` to make them do something. `P` is left
 * free for the planned power-off command, and F/B/L/R/X belong to driving.
 */
data class Trick(
    val index: Int,
    val name: String,
    val sub: String,
    val icon: ImageVector,
    val cmd: Char,
    val posture: Posture? = null,
    val spins: Boolean = false,
)

val Tricks: List<Trick> = listOf(
    Trick(0, "Stand", "all fours, ready", Icons.Rounded.AccessibilityNew, 'S', Posture.Stand),
    Trick(1, "Sit", "hold until next", Icons.Rounded.Chair, 'T', Posture.Sit),
    Trick(2, "Lie down", "belly to floor", Icons.Rounded.AirlineSeatFlat, 'D', Posture.Lie),
    Trick(3, "Paw", "offer front paw", Icons.Rounded.Pets, 'A'),
    Trick(4, "Spin", "360° in place", Icons.Rounded.Autorenew, 'N', spins = true),
    Trick(5, "Rest", "sleep, motors off", Icons.Rounded.Bedtime, 'Z', Posture.Rest),
    Trick(6, "Speak", "three barks", Icons.Rounded.Campaign, 'K'),
    Trick(7, "High five", "raise paw high", Icons.Rounded.BackHand, 'H'),
    Trick(8, "Bow", "front down, tail up", Icons.Rounded.SelfImprovement, 'W'),
    Trick(9, "Shake", "full-body shake", Icons.Rounded.Vibration, 'V'),
    Trick(10, "Dance", "side-step rhythm", Icons.Rounded.MusicNote, 'C'),
    Trick(11, "Play dead", "roll to side", Icons.Rounded.AirlineSeatFlatAngled, 'Y', Posture.Lie),
    Trick(12, "Jump", "small hop", Icons.Rounded.ArrowUpward, 'J'),
    Trick(13, "Stretch", "long front stretch", Icons.Rounded.SportsGymnastics, 'E'),
    Trick(14, "Wag", "tail wag 5 s", Icons.Rounded.Pets, 'G'),
)

/** A bonded (paired) Bluetooth Classic device. */
data class BtDevice(
    val name: String,
    val address: String,
    /** Heracles collars are the only ones we can actually drive. */
    val supported: Boolean,
)
