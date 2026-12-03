package com.zsp.today.module.lingfang

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.zsp.today.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * @decs:
 * @author: 郑少鹏
 * @date: 2026/12/3 21:29
 * @version: v 1.0
 */
class FengShuiCompassActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_feng_shui_compass)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val composeView = findViewById<ComposeView>(R.id.compose_view)
        composeView.setContent {
            val compassData = rememberLiveCompassData()
            FengShuiScreen(
                data = compassData, onSettingsClick = { finish() })
        }

    }
}

@Composable
private fun rememberLiveCompassData(): CompassData {
    val context = LocalContext.current
    var data by remember { mutableStateOf(CompassData()) }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val magneticSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
        val tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)

        val rotMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var lastUpdateMs = 0L
        var anyAvailable = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val now = System.currentTimeMillis()
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg =
                            ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        val pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
                        val roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
                        val tilt = hypot(pitch, roll).coerceIn(0f, 90f)
                        if (now - lastUpdateMs >= 40L) {
                            lastUpdateMs = now
                            data = data.copy(
                                azimuth = deg, tiltAngle = round(tilt * 10f) / 10f
                            )
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        val mag = sqrt(
                            event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2]
                        )
                        data = data.copy(magneticField = round(mag * 10f) / 10f)
                    }

                    Sensor.TYPE_LIGHT -> {
                        data = data.copy(lightLux = round(event.values[0] * 10f) / 10f)
                    }

                    Sensor.TYPE_PRESSURE -> {
                        val alt = SensorManager.getAltitude(
                            SensorManager.PRESSURE_STANDARD_ATMOSPHERE, event.values[0]
                        )
                        data = data.copy(altitudeMeters = alt.roundToInt().coerceAtLeast(0))
                    }

                    Sensor.TYPE_AMBIENT_TEMPERATURE -> {
                        data = data.copy(temperatureC = round(event.values[0] * 10f) / 10f)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                data = data.copy(sensorHealthy = accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE)
            }
        }

        listOfNotNull(
            rotationVector, magneticSensor, lightSensor, pressureSensor, tempSensor
        ).forEach { sensor ->
            anyAvailable = true
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (!anyAvailable) {
            data = data.copy(sensorHealthy = false)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    LaunchedEffect(hasAudioPermission) {
        if (!hasAudioPermission) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val sampleRate = 16000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return@withContext

            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
            } catch (_: SecurityException) {
                return@withContext
            }

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                return@withContext
            }

            val buf = ShortArray(minBuf)
            try {
                recorder.startRecording()
                while (isActive) {
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            sumSq += buf[i].toDouble() * buf[i].toDouble()
                        }
                        val rms = sqrt(sumSq / read).coerceAtLeast(1.0)
                        val db = (20.0 * log10(rms / 32768.0) + 90.0).coerceIn(20.0, 110.0)
                        val roundedDb = (round(db * 10.0) / 10.0).toFloat()
                        withContext(Dispatchers.Main) {
                            data = data.copy(soundDb = roundedDb)
                        }
                    }
                }
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
            }
        }
    }

    return data
}