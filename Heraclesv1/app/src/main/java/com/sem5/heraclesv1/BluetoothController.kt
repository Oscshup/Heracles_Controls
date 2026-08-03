package com.sem5.heraclesv1

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Handles the Bluetooth Classic (SPP) connection to the HC-06 module.
 * All socket work runs on a background thread.
 *
 * The link is monitored so it drops itself automatically: the OS ACL-disconnect
 * broadcast (device powered off / out of range) and any failed write both tear
 * the socket down and fire [onConnectionLost] exactly once.
 */
@SuppressLint("MissingPermission")
class BluetoothController(context: Context) {

    companion object {
        private const val TAG = "BluetoothController"
        // Standard Serial Port Profile UUID — same for all HC-05 / HC-06 modules.
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private val appContext = context.applicationContext
    private val bluetoothManager: BluetoothManager =
        appContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    @Volatile private var connectedDevice: BluetoothDevice? = null

    private val scope = CoroutineScope(Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    /** True only between a successful connect and a disconnect/loss. Also the once-guard for loss. */
    private val connected = AtomicBoolean(false)
    private var aclReceiver: BroadcastReceiver? = null

    /**
     * Invoked on the main thread when an *established* link drops unexpectedly —
     * the collar is powered off, moves out of range, or a command fails to send.
     * Not called for an explicit [disconnect].
     */
    var onConnectionLost: (() -> Unit)? = null

    /** True if the phone has a Bluetooth radio and it's turned on. */
    fun isBluetoothReady(): Boolean =
        bluetoothAdapter != null && bluetoothAdapter.isEnabled

    /** All devices that have been paired with the phone. */
    fun pairedDevices(): List<BluetoothDevice> =
        bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()

    /** Connect to a paired device. Runs on the IO thread. */
    fun connect(device: BluetoothDevice, onResult: (Boolean, String?) -> Unit) {
        scope.launch {
            try {
                bluetoothAdapter?.cancelDiscovery()

                val newSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                newSocket.connect()

                socket = newSocket
                outputStream = newSocket.outputStream
                connectedDevice = device
                connected.set(true)
                registerAclReceiver()

                Log.d(TAG, "Connected to ${device.name}")
                withContext(Dispatchers.Main) { onResult(true, null) }
            } catch (e: IOException) {
                Log.e(TAG, "Connect failed", e)
                closeQuietly()
                connectedDevice = null
                connected.set(false)
                withContext(Dispatchers.Main) { onResult(false, e.message) }
            }
        }
    }

    /** Send a single command character (e.g. "S", "D", "F"). A failed write means the link is gone. */
    fun sendCommand(command: String) {
        scope.launch {
            try {
                outputStream?.write(command.toByteArray())
                outputStream?.flush()
                Log.d(TAG, "Sent: $command")
            } catch (e: IOException) {
                Log.e(TAG, "Send failed — link dropped", e)
                reportLoss()
            }
        }
    }

    /** Explicit teardown by the user. Does NOT fire [onConnectionLost]. */
    fun disconnect() {
        connected.set(false) // suppress any in-flight loss callback
        unregisterAclReceiver()
        closeQuietly()
        connectedDevice = null
    }

    fun isConnected(): Boolean = connected.get()

    // ── automatic loss detection ──────────────────────────────────
    private fun registerAclReceiver() {
        unregisterAclReceiver()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action != BluetoothDevice.ACTION_ACL_DISCONNECTED) return
                val device = IntentCompat.getParcelableExtra(
                    intent, BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java,
                )
                if (device?.address == connectedDevice?.address) {
                    Log.d(TAG, "ACL disconnected — link lost")
                    reportLoss()
                }
            }
        }
        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(BluetoothDevice.ACTION_ACL_DISCONNECTED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        aclReceiver = receiver
    }

    private fun unregisterAclReceiver() {
        aclReceiver?.let {
            try {
                appContext.unregisterReceiver(it)
            } catch (_: IllegalArgumentException) {
                // already unregistered
            }
        }
        aclReceiver = null
    }

    /** Tear down and notify — but only once per established connection. */
    private fun reportLoss() {
        if (!connected.compareAndSet(true, false)) return
        unregisterAclReceiver()
        closeQuietly()
        connectedDevice = null
        val callback = onConnectionLost
        mainHandler.post { callback?.invoke() }
    }

    private fun closeQuietly() {
        try {
            outputStream?.close()
        } catch (_: IOException) {
        }
        try {
            socket?.close()
        } catch (_: IOException) {
        }
        outputStream = null
        socket = null
    }
}
