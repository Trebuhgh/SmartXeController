package com.example.smartxecontroller

import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var controller: SmartXeController

    private lateinit var txtStatus: TextView
    private lateinit var txtAttitude: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtStatus = findViewById(R.id.txtStatus)
        txtAttitude = findViewById(R.id.txtAttitude)

        controller = SmartXeController(
            context = this,
            listener = object : SmartXeController.Listener {
                override fun onStatusChanged(connected: Boolean) {
                    runOnUiThread {
                        txtStatus.text = if (connected) "Verbunden" else "Nicht verbunden"
                    }
                }

                // Wir zeigen kein Log mehr in der UI
                override fun onLog(msg: String) {
                    // nichts tun
                }

                override fun onAttitudeUpdated(roll: Float, pitch: Float, yaw: Float) {
                    runOnUiThread {
                        txtAttitude.text = String.format(
                            "Roll: %.2f°   Pitch: %.2f°   Yaw: %.2f°",
                            roll, pitch, yaw
                        )
                    }
                }
            }
        )

        // --- Scan-Button ---
        findViewById<Button>(R.id.btnScan).setOnClickListener {
            controller.startScan()
        }

        // ==========================
        //  PAN (links/rechts)
        // ==========================

        // FAST
        setJoystickTouchListener(
            button = findViewById(R.id.btnPanLeftFast),
            onDown = { controller.panStep(direction = -1, fast = true) },
            onUp = { controller.panStep(direction = 0, fast = true) }
        )

        setJoystickTouchListener(
            button = findViewById(R.id.btnPanRightFast),
            onDown = { controller.panStep(direction = +1, fast = true) },
            onUp = { controller.panStep(direction = 0, fast = true) }
        )

        // SLOW
        setJoystickTouchListener(
            button = findViewById(R.id.btnPanLeftSlow),
            onDown = { controller.panStep(direction = -1, fast = false) },
            onUp = { controller.panStep(direction = 0, fast = false) }
        )

        setJoystickTouchListener(
            button = findViewById(R.id.btnPanRightSlow),
            onDown = { controller.panStep(direction = +1, fast = false) },
            onUp = { controller.panStep(direction = 0, fast = false) }
        )

        // ==========================
        //  TILT (hoch/runter)
        // ==========================

        // FAST
        setJoystickTouchListener(
            button = findViewById(R.id.btnTiltUpFast),
            onDown = { controller.tiltStep(direction = -1, fast = true) },
            onUp = { controller.tiltStep(direction = 0, fast = true) }
        )

        setJoystickTouchListener(
            button = findViewById(R.id.btnTiltDownFast),
            onDown = { controller.tiltStep(direction = +1, fast = true) },
            onUp = { controller.tiltStep(direction = 0, fast = true) }
        )

        // SLOW
        setJoystickTouchListener(
            button = findViewById(R.id.btnTiltUpSlow),
            onDown = { controller.tiltStep(direction = -1, fast = false) },
            onUp = { controller.tiltStep(direction = 0, fast = false) }
        )

        setJoystickTouchListener(
            button = findViewById(R.id.btnTiltDownSlow),
            onDown = { controller.tiltStep(direction = +1, fast = false) },
            onUp = { controller.tiltStep(direction = 0, fast = false) }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        controller.disconnect()
    }

    /**
     * Hilfsfunktion: setzt einen Touch-Listener, der beim Drücken den
     * Joystick-Befehl sendet und beim Loslassen wieder 0 sendet.
     */
    private fun setJoystickTouchListener(
        button: Button,
        onDown: () -> Unit,
        onUp: () -> Unit
    ) {
        button.setOnTouchListener { _: View, event: MotionEvent ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    onDown()
                    true
                }
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> {
                    onUp()
                    true
                }
                else -> false
            }
        }
    }
}
