package com.sem5.heraclesv1

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

/**
 * Handles Bluetooth Classic (SPP) connection to the HC-06 module.
 * All socket work runs on a background thread.
 */
@SuppressLint("MissingPermission")
class BluetoothController(private val context: Context) {

    companion object {
        private const val TAG = "BluetoothController"
        // Standard Serial Port Profile UUID — same for all HC-05 / HC-06 modules.
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private val bluetoothManager: BluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter

    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    private val scope = CoroutineScope(Dispatchers.IO)

    /** True if the phone has a Bluetooth radio and it's turned on. */
    fun isBluetoothReady(): Boolean =
        bluetoothAdapter != null && bluetoothAdapter.isEnabled

    /** All devices that have been paired with the phone. */
    fun pairedDevices(): List<BluetoothDevice> =
        bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()

    /** Connect to a paired device. Runs on IO thread. */
    fun connect(device: BluetoothDevice, onResult: (Boolean, String?) -> Unit) {
        scope.launch {
            try {
                bluetoothAdapter?.cancelDiscovery()

                val newSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                newSocket.connect()

                socket = newSocket
                outputStream = newSocket.outputStream

                Log.d(TAG, "Connected to ${device.name}")
                withContext(Dispatchers.Main) { onResult(true, null) }
            } catch (e: IOException) {
                Log.e(TAG, "Connect failed", e)
                try { socket?.close() } catch (_: IOException) {}
                socket = null
                outputStream = null
                withContext(Dispatchers.Main) { onResult(false, e.message) }
            }
        }
    }

    /** Send a single command character (e.g. "S", "D", "F"). */
    fun sendCommand(command: String) {
        scope.launch {
            try {
                outputStream?.write(command.toByteArray())
                outputStream?.flush()
                Log.d(TAG, "Sent: $command")
            } catch (e: IOException) {
                Log.e(TAG, "Send failed", e)
            }
        }
    }

    /** Close the socket. */
    fun disconnect() {
        try {
            outputStream?.close()
            socket?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Disconnect error", e)
        }
        outputStream = null
        socket = null
    }

    fun isConnected(): Boolean = socket?.isConnected == true
}