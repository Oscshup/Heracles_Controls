package com.sem5.heraclesv1.control

import android.bluetooth.BluetoothDevice
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sem5.heraclesv1.BluetoothController
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class LinkState { Idle, Connecting, Linked, Weak, Lost }

enum class Gait(val label: String) { Stand("Stand"), Walk("Walk"), Trot("Trot"), Bound("Bound") }

data class PairedDevice(val name: String, val address: String, val device: BluetoothDevice)

/**
 * Single source of truth for the control app. Wraps the existing
 * [BluetoothController] (HC-06 Bluetooth Classic, write-only SPP) and turns the
 * rich twin-stick UI into the robot's discrete single-char command protocol.
 *
 * The HC-06 link only carries outbound commands, so battery / RSSI / thermals /
 * servo telemetry are simulated ([sim]) purely to animate the dashboards — they
 * are demo data, not readings from the dog.
 */
class HeraclesState(context: Context) {

    private val bt = BluetoothController(context.applicationContext)

    init {
        // The controller drops the link on its own when the collar powers off or
        // moves out of range; reflect that as "Link lost".
        bt.onConnectionLost = { onLinkLost() }
    }

    // ── connection ────────────────────────────────────────────────
    var link by mutableStateOf(LinkState.Idle); private set
    var deviceName by mutableStateOf<String?>(null); private set
    var lastError by mutableStateOf<String?>(null); private set
    var devices by mutableStateOf<List<PairedDevice>>(emptyList()); private set

    // ── vitals ────────────────────────────────────────────────────
    // The HC-06 link is write-only, so Heracles doesn't actually report any of
    // these back yet. `demo` fills the dashboards with simulated values (clearly
    // badged) for previewing; turn it off to see the true state. As you add a
    // read path on the robot + BluetoothController, flip the matching `reports*`
    // flag on and feed the real value in — the UI will then show it as live.
    var demo by mutableStateOf(true)
    var reportsBattery by mutableStateOf(false)
    var reportsSignal by mutableStateOf(false)
    var reportsThermals by mutableStateOf(false)
    var reportsServos by mutableStateOf(false)
    var rssi by mutableIntStateOf(-54); private set
    var latency by mutableIntStateOf(24); private set
    var battery by mutableIntStateOf(68); private set

    // A metric is shown only when connected AND either the firmware reports it or
    // demo mode is on. `isDemo(reports)` says the shown value is simulated, not real.
    fun available(reports: Boolean): Boolean = isLive && (reports || demo)
    fun isDemo(reports: Boolean): Boolean = demo && !reports

    // ── control ───────────────────────────────────────────────────
    var gait by mutableStateOf(Gait.Walk); private set
    var facing by mutableFloatStateOf(0f)          // dog-preview heading, degrees
    var awake by mutableStateOf(true); private set
    var lastCommand by mutableStateOf<String?>(null); private set
    private var lastDrive: Char? = null

    // ── settings / calibration ────────────────────────────────────
    // geo-fence · voice commands · obstacle stop · haptics
    val switches = mutableStateListOf(true, false, true, true)
    var maxSpeed by mutableFloatStateOf(0.70f)     // 0..1  → capTxt = *2.4 m/s
    var deadzone by mutableFloatStateOf(0.12f)     // 0..0.30 normalized
    var calibrated by mutableStateOf(false); private set

    // ── labours (basic postures) ──────────────────────────────────
    var lastPosture by mutableStateOf<String?>(null); private set

    val isLive: Boolean get() = link == LinkState.Linked || link == LinkState.Weak

    // ── bluetooth passthrough ─────────────────────────────────────
    fun bluetoothReady(): Boolean = bt.isBluetoothReady()

    fun refreshDevices() {
        devices = try {
            bt.pairedDevices().map { PairedDevice(it.name ?: it.address, it.address, it) }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    fun connect(target: PairedDevice) {
        lastError = null
        link = LinkState.Connecting
        deviceName = target.name
        bt.connect(target.device) { ok, err ->
            if (ok) {
                link = LinkState.Linked
                rssi = -56
            } else {
                link = LinkState.Idle
                deviceName = null
                lastError = err ?: "Connection failed"
            }
        }
    }

    fun dropLink() {
        bt.disconnect()
        link = LinkState.Idle
        deviceName = null
        lastDrive = null
    }

    /** Fired by [BluetoothController] when an established link drops unexpectedly. */
    private fun onLinkLost() {
        if (link == LinkState.Idle) return // already torn down explicitly
        link = LinkState.Lost
        lastDrive = null
    }

    fun dispose() = bt.disconnect()

    // ── command layer ─────────────────────────────────────────────
    /** Wrap + transmit a single command char, matching the firmware protocol: `<S>`. */
    fun send(cmd: Char, label: String) {
        if (!isLive) return
        bt.sendCommand("<$cmd>")
        lastCommand = "$cmd · $label"
    }

    /**
     * Fold the two sticks into the robot's discrete command set and transmit
     * only when the intent changes, so a continuous drag doesn't flood the link.
     * Left stick = translate (forward/back); right stick = turn (point to turn).
     */
    fun drive(left: StickVector, right: StickVector) {
        val dz = deadzone
        val lm = left.magnitude
        val rm = right.magnitude
        val intent: Char = when {
            lm > dz && abs(left.y) >= abs(left.x) -> if (left.y < 0f) 'F' else 'B'
            rm > dz && abs(right.x) >= abs(right.y) -> if (right.x < 0f) 'L' else 'R'
            lm > dz && abs(left.x) > abs(left.y) -> if (left.x < 0f) 'L' else 'R'
            else -> 'X'
        }
        if (intent != lastDrive) {
            lastDrive = intent
            send(intent, driveLabel(intent))
        }
    }

    private fun driveLabel(c: Char): String = when (c) {
        'F' -> "FORWARD"; 'B' -> "BACKWARD"; 'L' -> "LEFT"; 'R' -> "RIGHT"; else -> "STOP"
    }

    fun selectGait(g: Gait) {
        gait = g
        if (g == Gait.Stand) send('S', "STAND")
    }

    fun sit() = send('D', "LAY DOWN")

    fun emergencyStop() {
        lastDrive = 'X'
        send('X', "EMERGENCY STOP")
    }

    fun toggleAwake() {
        awake = !awake
        if (awake) send('S', "AWAKEN") else send('D', "REST")
    }

    /** Quick action / macro with no dedicated firmware char yet — logged, not transmitted. */
    fun macro(label: String) {
        lastCommand = "$label · macro"
    }

    fun toggleSwitch(i: Int) {
        switches[i] = !switches[i]
    }

    fun toggleCalibrated() {
        calibrated = !calibrated
    }

    /**
     * Send one of the basic postures. Stand/Lay down use the firmware's existing
     * `S`/`D`; Sit/Rest use new chars (`T`/`Z`) — handle those on the robot, or
     * repoint them at `D` in the Labours screen's posture list.
     */
    fun posture(name: String, cmd: Char) {
        lastPosture = name
        send(cmd, name.uppercase())
    }

    // ── simulated telemetry loop (driven from a LaunchedEffect) ────
    suspend fun runTelemetry() {
        while (true) {
            delay(1300)
            if (!demo || !isLive) continue
            val r = max(-92, min(-42, rssi + ((Random.nextFloat() - 0.5f) * 7f).roundToIntSafe()))
            rssi = r
            latency = (18 + Random.nextFloat() * 16f).toInt()
            link = if (r < -80) LinkState.Weak else LinkState.Linked
            if (Random.nextFloat() < 0.12f && battery > 1) battery -= 1
        }
    }
}

private fun Float.roundToIntSafe(): Int = Math.round(this)
