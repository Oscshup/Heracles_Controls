package com.sem5.heraclesv1.control

import android.bluetooth.BluetoothDevice
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sem5.heraclesv1.BluetoothController
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Single source of truth for the controller app.
 *
 * Wraps [BluetoothController] (HC-06, Bluetooth Classic SPP, write-only). Because
 * the link is Classic and not BLE, there is no RSSI / latency / packet-loss data
 * to show, so those parts of the design are left out rather than filled with
 * numbers the radio cannot produce.
 */
class HeraclesState(context: Context) {

    private val bt = BluetoothController(context.applicationContext)

    init {
        bt.onConnectionLost = { onLinkLost() }
    }

    // ── navigation ────────────────────────────────────────────────
    var page by mutableStateOf(Page.Controller)
    var tricksSheetOpen by mutableStateOf(false); private set

    fun go(target: Page) {
        page = target
        tricksSheetOpen = false
    }

    fun openTricksSheet() { tricksSheetOpen = true }
    fun closeTricksSheet() { tricksSheetOpen = false }

    // ── link ──────────────────────────────────────────────────────
    var link by mutableStateOf(LinkState.Lost); private set
    var deviceName by mutableStateOf<String?>(null); private set
    var deviceAddress by mutableStateOf<String?>(null); private set
    var pendingAddress by mutableStateOf<String?>(null); private set
    var lastError by mutableStateOf<String?>(null); private set
    var devices by mutableStateOf<List<BtDevice>>(emptyList()); private set
    var uptimeSec by mutableIntStateOf(0); private set
    var attempts by mutableIntStateOf(0); private set

    val isLive: Boolean get() = link == LinkState.Linked

    fun bluetoothReady(): Boolean = bt.isBluetoothReady()

    fun refreshDevices() {
        devices = try {
            bt.pairedDevices().map { d ->
                val name = d.name ?: d.address
                BtDevice(name, d.address, supported = isCollar(name))
            }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    private fun isCollar(name: String): Boolean {
        val n = name.uppercase()
        return n.contains("HERACLES") || n.startsWith("HC-")
    }

    private fun rawDevice(address: String): BluetoothDevice? =
        try {
            bt.pairedDevices().firstOrNull { it.address == address }
        } catch (_: SecurityException) {
            null
        }

    fun connect(device: BtDevice) {
        val raw = rawDevice(device.address) ?: return
        lastError = null
        attempts += 1
        link = LinkState.Connecting
        pendingAddress = device.address
        bt.connect(raw) { ok, err ->
            pendingAddress = null
            if (ok) {
                link = LinkState.Linked
                deviceName = device.name
                deviceAddress = device.address
                uptimeSec = 0
            } else {
                link = LinkState.Lost
                lastError = err ?: "Connection failed"
            }
        }
    }

    /** Reconnect to the collar we were last on, else the first supported paired device. */
    fun reconnect() {
        if (link == LinkState.Connecting) return
        val target = devices.firstOrNull { it.address == deviceAddress }
            ?: devices.firstOrNull { it.supported }
            ?: return
        connect(target)
    }

    fun disconnect() {
        bt.disconnect()
        link = LinkState.Lost
        pendingAddress = null
        lastDrive = null
        uptimeSec = 0
    }

    private fun onLinkLost() {
        if (link == LinkState.Lost) return
        link = LinkState.Lost
        pendingAddress = null
        lastDrive = null
        uptimeSec = 0
    }

    fun dispose() = bt.disconnect()

    // ── control ───────────────────────────────────────────────────
    var walk by mutableStateOf(StickVector.Zero); private set
    var turn by mutableStateOf(StickVector.Zero); private set
    var yawDeg by mutableFloatStateOf(0f); private set
    var posture by mutableStateOf(Posture.Stand); private set

    val walkDeadzone = 0.12f
    val turnDeadzone = 0.15f
    val maxSpeed = 1.6f

    val speed: Float get() = (if (walk.magnitude < walkDeadzone) 0f else walk.magnitude) * maxSpeed
    val aiming: Boolean get() = isLive && turn.magnitude >= turnDeadzone
    val facingDeg: Float get() = ((yawDeg % 360f) + 360f) % 360f
    val aimDeg: Float get() = if (aiming) turn.headingDeg else facingDeg

    fun onWalk(v: StickVector) { walk = v; pushDrive() }
    fun onTurn(v: StickVector) { turn = v; pushDrive() }

    /** Touching a stick while not standing stands Heracles up first. */
    fun onStickPressed() {
        if (posture != Posture.Stand) applyPosture(Posture.Stand)
    }

    private fun applyPosture(p: Posture) {
        posture = p
        val cmd = when (p) {
            Posture.Stand -> 'S'
            Posture.Sit -> 'T'
            Posture.Lie -> 'D'
            Posture.Rest -> 'Z'
        }
        sendCommand(cmd)
    }

    /** Point-to-turn: step yaw toward the aim heading, max 6 degrees per 60 ms tick. */
    fun stepYaw() {
        if (!aiming) return
        val target = turn.headingDeg
        val delta = ((target - yawDeg + 540f) % 360f) - 180f
        if (abs(delta) < 0.6f) return
        yawDeg += max(-6f, min(6f, delta))
    }

    fun spin() { yawDeg += 360f }

    // ── command layer ─────────────────────────────────────────────
    private var lastDrive: Char? = null
    var lastCommand by mutableStateOf<String?>(null); private set

    /** Wrap and transmit one char, matching the firmware frame protocol. */
    fun sendCommand(cmd: Char) {
        if (!isLive) return
        bt.sendCommand("<" + cmd + ">")
        lastCommand = cmd.toString()
    }

    /**
     * Fold both sticks into the discrete command set the robot understands, and
     * transmit only on change. The handoff suggests streaming at 20 Hz, but this
     * firmware blocks during a movement and the link runs at 9600 baud, so
     * send-on-change is used instead.
     */
    private fun pushDrive() {
        if (!isLive) return
        val w = walk
        val t = turn
        val intent: Char = when {
            w.magnitude > walkDeadzone && abs(w.y) >= abs(w.x) -> if (w.y < 0f) 'F' else 'B'
            t.magnitude > turnDeadzone && abs(t.x) >= abs(t.y) -> if (t.x < 0f) 'L' else 'R'
            w.magnitude > walkDeadzone && abs(w.x) > abs(w.y) -> if (w.x < 0f) 'L' else 'R'
            else -> 'X'
        }
        if (intent != lastDrive) {
            lastDrive = intent
            sendCommand(intent)
        }
    }

    // ── tricks ────────────────────────────────────────────────────
    var runningTrick by mutableStateOf<Int?>(null); private set
    var trickProgress by mutableFloatStateOf(0f); private set

    val runningTrickName: String? get() = runningTrick?.let { Tricks[it].name }
    val trickRunning: Boolean get() = runningTrick != null && trickProgress < 1f

    /**
     * Dispatch a trick. The progress bar is an estimate: the HC-06 link is
     * write-only, so the robot cannot acknowledge or report real progress.
     */
    fun runTrick(trick: Trick) {
        if (!isLive) return
        sendCommand(trick.cmd)
        if (trick.spins) spin()
        runningTrick = trick.index
        trickProgress = 0f
    }

    fun stopTrick() {
        runningTrick = null
        trickProgress = 0f
    }

    private fun finishTrick() {
        val t = runningTrick?.let { Tricks[it] } ?: return
        t.posture?.let { posture = it }
    }

    // ── background loops, driven from LaunchedEffects ─────────────
    suspend fun runYawLoop() {
        while (true) {
            delay(60)
            stepYaw()
        }
    }

    suspend fun runUptimeLoop() {
        while (true) {
            delay(1000)
            if (isLive) uptimeSec += 1
        }
    }

    suspend fun runTrickProgress() {
        while (true) {
            delay(80)
            if (runningTrick == null || trickProgress >= 1f) continue
            val p = trickProgress + 0.08f
            if (p >= 1f) {
                trickProgress = 1f
                finishTrick()
            } else {
                trickProgress = p
            }
        }
    }
}
