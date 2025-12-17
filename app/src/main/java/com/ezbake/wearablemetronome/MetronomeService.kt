package com.ezbake.wearablemetronome

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Binder
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Foreground Service that keeps the metronome running even when the display is off
 */
class MetronomeService : Service() {

    private val binder = MetronomeBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    
    // State
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
    
    private val _bpm = MutableStateFlow(120)
    val bpm: StateFlow<Int> = _bpm.asStateFlow()
    
    private val _vibrationMode = MutableStateFlow(VibrationMode.MEDIUM)
    val vibrationMode: StateFlow<VibrationMode> = _vibrationMode.asStateFlow()
    
    private val _hasAmplitudeControl = MutableStateFlow(false)
    val hasAmplitudeControl: StateFlow<Boolean> = _hasAmplitudeControl.asStateFlow()

    // Audio
    private var soundPool: SoundPool? = null
    private var beepSoundId: Int = -1
    private var isSoundLoaded = false

    // Vibration
    private lateinit var vibrator: Vibrator

    // Wake lock to keep CPU running
    private lateinit var wakeLock: PowerManager.WakeLock

    // Metronome job
    private var metronomeJob: Job? = null

    companion object {
        const val NOTIFICATION_ID = 1
        const val CHANNEL_ID = "metronome_channel"
        const val TAG = "MetronomeService"
        
        const val MIN_BPM = 40
        const val MAX_BPM = 240
    }

    inner class MetronomeBinder : Binder() {
        fun getService(): MetronomeService = this@MetronomeService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service onCreate")
        
        // Initialize vibrator
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        _hasAmplitudeControl.value = vibrator.hasAmplitudeControl()
        
        // Initialize wake lock
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "WearableMetronome::MetronomeWakeLock"
        )
        
        // Initialize SoundPool
        initSoundPool()
        
        // Create notification channel
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service onStartCommand")
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service onDestroy")
        stopMetronome()
        serviceScope.cancel()
        soundPool?.release()
        if (wakeLock.isHeld) {
            wakeLock.release()
        }
    }

    private fun initSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool?.setOnLoadCompleteListener { _, _, status ->
            isSoundLoaded = status == 0
            Log.d(TAG, "Sound loaded: $isSoundLoaded")
        }

        try {
            beepSoundId = soundPool?.load(this, R.raw.beep, 1) ?: -1
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load beep sound: ${e.message}")
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Metronome",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps the metronome running"
            setShowBadge(false)
        }
        
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val vibModeText = when (_vibrationMode.value) {
            VibrationMode.OFF -> "Vib: Off"
            VibrationMode.LOW -> "Vib: Low"
            VibrationMode.MEDIUM -> "Vib: Med"
            VibrationMode.HIGH -> "Vib: High"
        }

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Metronome")
            .setContentText("${_bpm.value} BPM • $vibModeText")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    // Public methods for controlling the metronome
    
    fun setBpm(newBpm: Int) {
        _bpm.value = newBpm.coerceIn(MIN_BPM, MAX_BPM)
        if (_isRunning.value) {
            // Update notification
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.notify(NOTIFICATION_ID, createNotification())
        }
    }

    fun increaseBpm() {
        if (_bpm.value < MAX_BPM) {
            setBpm(_bpm.value + 1)
        }
    }

    fun decreaseBpm() {
        if (_bpm.value > MIN_BPM) {
            setBpm(_bpm.value - 1)
        }
    }

    fun cycleVibrationMode() {
        _vibrationMode.value = _vibrationMode.value.next()
        if (_isRunning.value) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.notify(NOTIFICATION_ID, createNotification())
        }
    }

    fun startMetronome() {
        if (_isRunning.value) return
        
        Log.d(TAG, "Starting metronome")
        _isRunning.value = true
        
        // Acquire wake lock to keep CPU running
        if (!wakeLock.isHeld) {
            wakeLock.acquire(10 * 60 * 1000L) // 10 minutes max, will re-acquire if needed
        }
        
        // Start as foreground service
        startForeground(NOTIFICATION_ID, createNotification())
        
        // Start the metronome loop
        metronomeJob = serviceScope.launch {
            while (_isRunning.value) {
                tick()
                
                // Re-acquire wake lock if needed (for long sessions)
                if (!wakeLock.isHeld) {
                    wakeLock.acquire(10 * 60 * 1000L)
                }
                
                val intervalMs = (60_000L / _bpm.value)
                delay(intervalMs)
            }
        }
    }

    fun stopMetronome() {
        Log.d(TAG, "Stopping metronome")
        _isRunning.value = false
        metronomeJob?.cancel()
        metronomeJob = null
        
        // Release wake lock
        if (wakeLock.isHeld) {
            wakeLock.release()
        }
        
        // Stop foreground service but keep service running for binding
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    fun toggleMetronome() {
        if (_isRunning.value) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }

    private fun tick() {
        // Always play sound
        playSound()
        
        // Vibrate based on mode
        if (_vibrationMode.value != VibrationMode.OFF) {
            vibrate()
        }
    }

    private fun playSound() {
        if (isSoundLoaded && beepSoundId != -1) {
            soundPool?.play(
                beepSoundId,
                1.0f,
                1.0f,
                1,
                0,
                1.0f
            )
        }
    }

    private fun vibrate() {
        try {
            val mode = _vibrationMode.value
            val amplitude = if (_hasAmplitudeControl.value) {
                mode.toAmplitude()
            } else {
                VibrationEffect.DEFAULT_AMPLITUDE
            }
            val duration = mode.toDurationMs()

            if (amplitude > 0 && duration > 0) {
                val effect = VibrationEffect.createOneShot(duration, amplitude)
                vibrator.vibrate(effect)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Vibration error: ${e.message}")
        }
    }
}
