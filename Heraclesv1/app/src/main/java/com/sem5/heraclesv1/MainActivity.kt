package com.sem5.heraclesv1

import android.Manifest
import android.app.AlertDialog
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var bt: BluetoothController
    private lateinit var statusText: TextView
    private lateinit var statusDot: TextView
    private lateinit var lastCmdText: TextView

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.all { it.value }) showDeviceChooser()
        else toast("Bluetooth permissions denied")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()          // full dark screen, no title bar
        setContentView(R.layout.activity_main)

        bt = BluetoothController(this)
        statusText  = findViewById(R.id.statusText)
        statusDot   = findViewById(R.id.statusDot)
        lastCmdText = findViewById(R.id.lastCmdText)

        findViewById<Button>(R.id.connectButton).setOnClickListener { onConnectClicked() }

        bindCommand(R.id.standButton,   "S", "STAND")
        bindCommand(R.id.sitButton,     "D", "LAY DOWN")
        bindCommand(R.id.forwardButton, "F", "FORWARD")
        bindCommand(R.id.backButton,    "B", "BACKWARD")
        bindCommand(R.id.leftButton,    "L", "LEFT")
        bindCommand(R.id.rightButton,   "R", "RIGHT")
        bindCommand(R.id.stopButton,    "X", "STOP")

        setStatus(false, "Not connected")
    }

    /** Hook a button up to a command char, with haptic feedback. */
    private fun bindCommand(viewId: Int, cmd: String, label: String) {
        findViewById<Button>(viewId).setOnClickListener { v ->
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            send(cmd, label)
        }
    }

    private fun onConnectClicked() {
        if (!bt.isBluetoothReady()) {
            toast("Turn on Bluetooth first")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val needed = arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
            val missing = needed.filter {
                ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) {
                permissionLauncher.launch(missing.toTypedArray())
                return
            }
        }
        showDeviceChooser()
    }

    private fun showDeviceChooser() {
        val devices: List<BluetoothDevice> = bt.pairedDevices()
        if (devices.isEmpty()) {
            toast("No paired devices. Pair HC-06 in Bluetooth settings first.")
            return
        }
        val names = devices.map { it.name ?: it.address }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Select device")
            .setItems(names) { _, which -> connectTo(devices[which]) }
            .show()
    }

    private fun connectTo(device: BluetoothDevice) {
        setStatus(false, "Connecting to ${device.name}...")
        statusDot.setTextColor(Color.parseColor("#FFB020"))   // amber while connecting
        bt.connect(device) { success, error ->
            if (success) setStatus(true, "Connected · ${device.name}")
            else setStatus(false, "Failed: $error")
        }
    }

    private fun setStatus(connected: Boolean, msg: String) {
        statusText.text = msg
        statusDot.setTextColor(
            Color.parseColor(if (connected) "#00E5A0" else "#FF3B4E")
        )
    }

    private fun send(cmd: String, label: String) {
        if (!bt.isConnected()) {
            toast("Not connected")
            return
        }
        bt.sendCommand("<$cmd>")
        lastCmdText.text = "last sent:  $cmd   ·   $label"
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        super.onDestroy()
        bt.disconnect()
    }
}