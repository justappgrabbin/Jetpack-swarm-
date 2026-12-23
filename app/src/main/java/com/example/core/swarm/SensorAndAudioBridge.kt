package com.example.core.swarm

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Hardware sensor (accelerometer + ambient light) and acoustic synthesis (harmonic hum + TTS) bridge.
 * Zero dangerous permissions required.
 */
class SensorAndAudioBridge(
    context: Context,
    private val onSensorReading: (channel: SenseChannel, value: Double) -> Unit,
) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val accelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val lightSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)

    var accelActive: Boolean = false
        private set
    var lightActive: Boolean = false
        private set

    val hasAccel: Boolean get() = accelSensor != null
    val hasLight: Boolean get() = lightSensor != null

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    var speechEnabled: Boolean = false
        private set

    @Volatile
    private var humRunning: Boolean = false
    @Volatile
    private var humBaseHz: Double = 110.0
    @Volatile
    private var humModHz: Double = 220.0
    @Volatile
    private var humGain: Double = 0.08
    private var humThread: Thread? = null

    fun setAccelEnabled(enabled: Boolean): Boolean {
        if (enabled && accelSensor == null) return false
        accelActive = enabled
        refreshSensorRegistration()
        return true
    }

    fun setLightEnabled(enabled: Boolean): Boolean {
        if (enabled && lightSensor == null) return false
        lightActive = enabled
        refreshSensorRegistration()
        return true
    }

    private fun refreshSensorRegistration() {
        sensorManager?.unregisterListener(this)
        if (accelActive && accelSensor != null) {
            sensorManager?.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (lightActive && lightSensor != null) {
            sensorManager?.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> if (accelActive) {
                val mag = hypot(
                    hypot(event.values[0].toDouble(), event.values[1].toDouble()),
                    event.values[2].toDouble()
                )
                val normalized = (mag / 25.0).coerceIn(0.0, 1.0)
                onSensorReading(SenseChannel.ACCELERATION, normalized)
            }
            Sensor.TYPE_LIGHT -> if (lightActive) {
                val lux = event.values[0].toDouble()
                val normalized = (lux / 1000.0).coerceIn(0.0, 1.0)
                onSensorReading(SenseChannel.LIGHT, normalized)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun setSpeechEnabled(enabled: Boolean) {
        speechEnabled = enabled
        if (enabled && tts == null) {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    tts?.language = Locale.US
                }
            }
        } else if (!enabled) {
            tts?.stop()
        }
    }

    fun speak(text: String, movementRate: Float = 1.0f, evolutionPitch: Float = 1.0f) {
        if (!speechEnabled || !ttsReady) return
        tts?.setSpeechRate((0.9f + movementRate * 0.35f).coerceIn(0.7f, 1.6f))
        tts?.setPitch((0.8f + evolutionPitch * 0.45f).coerceIn(0.6f, 1.5f))
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "synthia_utter")
    }

    fun updateHumParams(beingActivation: Float, bins: List<Float>) {
        humBaseHz = 105.0 + 85.0 * beingActivation
        val harmonic = bins.getOrElse(0) { 0.3f } + bins.getOrElse(2) { 0.2f }
        humModHz = humBaseHz * (1.5 + harmonic * 0.6)
        humGain = (0.04 + (bins.firstOrNull() ?: 0f) * 0.08).coerceIn(0.03, 0.14)
    }

    fun setHumEnabled(enabled: Boolean) {
        if (enabled == humRunning) return
        if (enabled) {
            humRunning = true
            humThread = thread(start = true, isDaemon = true, name = "SynthiaHum") {
                val sampleRate = 22050
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(2048)
                val track = runCatching {
                    AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(minBuf)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()
                }.getOrNull() ?: return@thread

                val pcm = ShortArray(1024)
                var phase1 = 0.0
                var phase2 = 0.0
                runCatching { track.play() }
                while (humRunning) {
                    val inc1 = 2.0 * PI * humBaseHz / sampleRate
                    val inc2 = 2.0 * PI * humModHz / sampleRate
                    val g = humGain
                    for (i in pcm.indices) {
                        val s = (sin(phase1) * 0.65 + sin(phase2) * 0.35) * g
                        pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        phase1 = (phase1 + inc1) % (2.0 * PI)
                        phase2 = (phase2 + inc2) % (2.0 * PI)
                    }
                    runCatching { track.write(pcm, 0, pcm.size) }
                }
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        } else {
            humRunning = false
            humThread = null
        }
    }

    fun release() {
        sensorManager?.unregisterListener(this)
        setHumEnabled(false)
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
