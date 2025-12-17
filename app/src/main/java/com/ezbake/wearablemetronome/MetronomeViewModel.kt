package com.ezbake.wearablemetronome

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Vibration intensity mode - cycles through: MEDIUM -> HIGH -> OFF -> LOW -> MEDIUM
 */
enum class VibrationMode {
    OFF,
    LOW,
    MEDIUM,
    HIGH;
    
    fun next(): VibrationMode = when (this) {
        MEDIUM -> HIGH
        HIGH -> OFF
        OFF -> LOW
        LOW -> MEDIUM
    }
    
    fun toAmplitude(): Int = when (this) {
        OFF -> 0
        LOW -> 100
        MEDIUM -> 180
        HIGH -> 255
    }
    
    fun toDurationMs(): Long = when (this) {
        OFF -> 0L
        LOW -> 40L
        MEDIUM -> 60L
        HIGH -> 100L  // Longer, more impactful
    }
}

/**
 * ViewModel for the Metronome application
 * Delegates to MetronomeService for background operation
 */
class MetronomeViewModel(application: Application) : AndroidViewModel(application) {

    private var metronomeService: MetronomeService? = null
    private var isBound = false

    // Local state that mirrors service state
    private val _bpm = MutableStateFlow(120)
    val bpm: StateFlow<Int> = _bpm.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _vibrationMode = MutableStateFlow(VibrationMode.MEDIUM)
    val vibrationMode: StateFlow<VibrationMode> = _vibrationMode.asStateFlow()

    private val _hasAmplitudeControl = MutableStateFlow(false)
    val hasAmplitudeControl: StateFlow<Boolean> = _hasAmplitudeControl.asStateFlow()

    // Constants
    companion object {
        const val MIN_BPM = 40
        const val MAX_BPM = 240
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MetronomeService.MetronomeBinder
            metronomeService = binder.getService()
            isBound = true
            
            // Sync state from service
            viewModelScope.launch {
                metronomeService?.let { svc ->
                    launch { svc.bpm.collect { _bpm.value = it } }
                    launch { svc.isRunning.collect { _isRunning.value = it } }
                    launch { svc.vibrationMode.collect { _vibrationMode.value = it } }
                    launch { svc.hasAmplitudeControl.collect { _hasAmplitudeControl.value = it } }
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            metronomeService = null
            isBound = false
        }
    }

    init {
        // Start and bind to the service
        val intent = Intent(application, MetronomeService::class.java)
        application.startService(intent)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    /**
     * Increase BPM by 1
     */
    fun increaseBpm() {
        metronomeService?.increaseBpm() ?: run {
            if (_bpm.value < MAX_BPM) _bpm.value += 1
        }
    }

    /**
     * Decrease BPM by 1
     */
    fun decreaseBpm() {
        metronomeService?.decreaseBpm() ?: run {
            if (_bpm.value > MIN_BPM) _bpm.value -= 1
        }
    }

    /**
     * Set BPM to a specific value
     */
    fun setBpm(newBpm: Int) {
        metronomeService?.setBpm(newBpm) ?: run {
            _bpm.value = newBpm.coerceIn(MIN_BPM, MAX_BPM)
        }
    }

    /**
     * Cycle to the next vibration mode
     */
    fun cycleVibrationMode() {
        metronomeService?.cycleVibrationMode() ?: run {
            _vibrationMode.value = _vibrationMode.value.next()
        }
    }

    /**
     * Start the metronome
     */
    fun start() {
        metronomeService?.startMetronome()
    }

    /**
     * Stop the metronome
     */
    fun stop() {
        metronomeService?.stopMetronome()
    }

    /**
     * Toggle metronome on/off
     */
    fun toggleMetronome() {
        metronomeService?.toggleMetronome()
    }

    /**
     * Clean up when ViewModel is destroyed
     */
    override fun onCleared() {
        super.onCleared()
        if (isBound) {
            getApplication<Application>().unbindService(serviceConnection)
            isBound = false
        }
    }
}
