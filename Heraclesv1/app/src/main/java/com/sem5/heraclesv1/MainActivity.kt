package com.sem5.heraclesv1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.sem5.heraclesv1.control.HeraclesState
import com.sem5.heraclesv1.ui.HeraclesApp
import com.sem5.heraclesv1.ui.theme.HeraclesTheme

/**
 * Compose entry point. Owns the [HeraclesState] (so it can be torn down cleanly)
 * and brokers the Bluetooth runtime-permission dance on behalf of the UI.
 */
class MainActivity : ComponentActivity() {

    private lateinit var state: HeraclesState
    private var pendingReady: (() -> Unit)? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val ready = pendingReady
        pendingReady = null
        if (result.values.all { it }) ready?.invoke() else toast("Bluetooth permission denied")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        state = HeraclesState(this)
        setContent {
            HeraclesTheme {
                HeraclesApp(state = state, ensureBluetooth = ::ensureBluetooth)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Re-assert immersive full screen after dialogs / the permission sheet.
        if (hasFocus) hideSystemBars()
    }

    /** Immersive-sticky: use the whole panel, swipe an edge to reveal the bars. */
    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    /** Verify the radio is on and the runtime permissions are held, then run [onReady]. */
    private fun ensureBluetooth(onReady: () -> Unit) {
        if (!state.bluetoothReady()) {
            toast("Turn on Bluetooth first")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val needed = arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
            )
            val missing = needed.filter {
                ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
            }
            if (missing.isNotEmpty()) {
                pendingReady = onReady
                permissionLauncher.launch(missing.toTypedArray())
                return
            }
        }
        onReady()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        super.onDestroy()
        state.dispose()
    }
}
