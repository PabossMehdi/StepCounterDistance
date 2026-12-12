package com.example.stepcounterdistance
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var stepDetectorSensor: Sensor? = null

    private lateinit var tvSteps: TextView
    private lateinit var tvDistance: TextView
    private lateinit var btnToggle: Button
    private lateinit var btnSave: Button
    private lateinit var btnHistory: Button

    private var isTracking = false
    private var stepCount = 0

    // Average step length: 0.762 meters
    private val strideLengthInMeters = 0.762

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSteps = findViewById(R.id.tvSteps)
        tvDistance = findViewById(R.id.tvDistance)
        btnToggle = findViewById(R.id.btnToggle)
        btnSave = findViewById(R.id.btnSave)
        btnHistory = findViewById(R.id.btnHistory)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepDetectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)

        // Permission Check for Android 10+
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 100)
        }

        btnToggle.setOnClickListener {
            if (isTracking) stopTracking() else startTracking()
        }

        btnSave.setOnClickListener {
            showSaveDialog()
        }

        btnHistory.setOnClickListener {
            val intent = Intent(this, MainActivity2::class.java)
            startActivity(intent)
        }
    }

    private fun startTracking() {
        if (stepDetectorSensor != null) {
            // SENSOR_DELAY_FASTEST lagane se sensor bina delay k fast update dega
            sensorManager.registerListener(this, stepDetectorSensor, SensorManager.SENSOR_DELAY_FASTEST)
            isTracking = true
            btnToggle.text = "Stop Tracking"
            stepCount = 0 // Naye safar k liye steps reset
            updateUI()
        } else {
            Toast.makeText(this, "Step sensor not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopTracking() {
        sensorManager.unregisterListener(this)
        isTracking = false
        btnToggle.text = "Start Tracking with Pabo App"
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_DETECTOR) {
            stepCount++
            updateUI()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun updateUI() {
        val distance = stepCount * strideLengthInMeters
        tvSteps.text = "Steps: $stepCount"
        tvDistance.text = "Distance: ${String.format(Locale.US, "%.2f", distance)} m"
    }

    private fun showSaveDialog() {
        val distance = stepCount * strideLengthInMeters
        if (distance == 0.0) {
            Toast.makeText(this, "No distance to save!", Toast.LENGTH_SHORT).show()
            return
        }

        val input = EditText(this)
        input.hint = "e.g., Main Gate to Lobby"

        AlertDialog.Builder(this)
            .setTitle("Save Location")
            .setMessage("Is distance ka naam likhein:")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val locationName = input.text.toString().trim()
                if (locationName.isNotEmpty()) {
                    saveDistanceWithLabel(distance, locationName)
                } else {
                    Toast.makeText(this, "Naam likhna zaroori hai!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveDistanceWithLabel(distance: Double, locationName: String) {
        val sharedPreferences = getSharedPreferences("DistanceHistoryPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        val timestamp = System.currentTimeMillis().toString()
        val dataToSave = "${distance.toFloat()}|$locationName"

        editor.putString(timestamp, dataToSave)
        editor.apply()

        Toast.makeText(this, "Saved successfully!", Toast.LENGTH_SHORT).show()
    }
}