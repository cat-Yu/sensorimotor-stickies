package com.example.stickydebugger.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stickydebugger.ble.BleRepository
import com.example.stickydebugger.data.*
import com.example.stickydebugger.logging.LogManager
import com.example.stickydebugger.logging.SessionLogger
import com.example.stickydebugger.measurement.LatencyState
import com.example.stickydebugger.measurement.LatencyTracker
import com.example.stickydebugger.measurement.PacketLossState
import com.example.stickydebugger.measurement.PacketLossTracker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

data class SensingDeviceMetrics(
    val latency: LatencyState = LatencyState(),
    val packetLoss: PacketLossState = PacketLossState(),
    val imuRateHz: Int = 100,
    val tactileRateHz: Int = 30,
    val rttPingIntervalSec: Int = 0
)

data class FeedbackDeviceMetrics(
    val lastWriteRttMs: Long? = null,
    val lastWriteOneWayMs: Long? = null,
    val lastEchoRttMs: Long? = null,
    val lastEchoOneWayMs: Long? = null,
    val rttPingIntervalSec: Int = 0
)

class CharacterizationViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        /** Sliding window size for the live IMU chart; matches the chart's horizontal scale. */
        const val IMU_HISTORY_SIZE = 100
    }

    val bleRepository = BleRepository(application.applicationContext, viewModelScope)
    private val logManager = LogManager(application.applicationContext)
    private val sessionLogger = SessionLogger(logManager)

    // Per-device trackers
    private val latencyTrackers = mutableMapOf<String, LatencyTracker>()
    private val packetLossTrackers = mutableMapOf<String, PacketLossTracker>()

    // RTT ping jobs per device
    private val pingJobs = mutableMapOf<String, Job>()
    private val pingSeqCounter = AtomicInteger(0)

    // --- Public state ---

    val availableDevices = bleRepository.availableDevices
    val connectedDevices = bleRepository.connectedDevices
    val deviceStatuses = bleRepository.deviceStatuses

    private val _sensingMetrics = MutableStateFlow<Map<String, SensingDeviceMetrics>>(emptyMap())
    val sensingMetrics: StateFlow<Map<String, SensingDeviceMetrics>> = _sensingMetrics.asStateFlow()

    private val _feedbackMetrics = MutableStateFlow<Map<String, FeedbackDeviceMetrics>>(emptyMap())
    val feedbackMetrics: StateFlow<Map<String, FeedbackDeviceMetrics>> = _feedbackMetrics.asStateFlow()

    // Live visualization state: recent IMU samples and latest tactile frame, per sensing device
    private val _imuHistory = MutableStateFlow<Map<String, List<ImuSample>>>(emptyMap())
    val imuHistory: StateFlow<Map<String, List<ImuSample>>> = _imuHistory.asStateFlow()

    private val _liveTactileMatrix = MutableStateFlow<Map<String, FloatArray>>(emptyMap())
    val liveTactileMatrix: StateFlow<Map<String, FloatArray>> = _liveTactileMatrix.asStateFlow()

    private val _isSessionActive = MutableStateFlow(false)
    val isSessionActive: StateFlow<Boolean> = _isSessionActive.asStateFlow()

    private var timedSessionJob: Job? = null
    private val _sessionRemainingMs = MutableStateFlow<Long?>(null)
    val sessionRemainingMs: StateFlow<Long?> = _sessionRemainingMs.asStateFlow()

    val hasStoragePermission: Boolean get() = logManager.hasStoragePermission()
    fun getStoragePermissionIntent() = logManager.getPermissionIntent()

    init {
        // Collect IMU samples → route to trackers and logger
        bleRepository.imuSamples.onEach { sample ->
            val latencyTracker = latencyTrackers.getOrPut(sample.deviceAddress) { LatencyTracker() }
            val packetLossTracker = packetLossTrackers.getOrPut(sample.deviceAddress) {
                PacketLossTracker(sample.deviceAddress)
            }

            latencyTracker.onImuSample(sample)
            packetLossTracker.onImuSample(sample)

            updateSensingMetrics(sample.deviceAddress, latencyTracker, packetLossTracker)

            _imuHistory.update { map ->
                val window = (map[sample.deviceAddress] ?: emptyList()) + sample
                map + (sample.deviceAddress to window.takeLast(IMU_HISTORY_SIZE))
            }

            if (sessionLogger.isActive) {
                sessionLogger.logImuSample(sample, latencyTracker.state.value)
            }
        }.launchIn(viewModelScope)

        // Collect tactile samples
        bleRepository.tactileSamples.onEach { sample ->
            packetLossTrackers[sample.deviceAddress]?.onTactileSample(sample)

            _liveTactileMatrix.update { map ->
                map + (sample.deviceAddress to FloatArray(sample.values.size) { i -> sample.values[i].toFloat() })
            }

            if (sessionLogger.isActive) {
                sessionLogger.logTactileSample(sample)
            }
        }.launchIn(viewModelScope)

        // Collect echo ping results (from both sensing and feedback devices)
        bleRepository.echoPingResults.onEach { result ->
            val tracker = latencyTrackers.getOrPut(result.deviceAddress) { LatencyTracker() }
            tracker.onEchoPingResult(result)
            // Update feedback metrics if it's a feedback device
            val isFeedback = connectedDevices.value.any { it.address == result.deviceAddress && it.type == DeviceType.FEEDBACK }
            if (isFeedback) {
                _feedbackMetrics.update { map ->
                    val existing = map[result.deviceAddress] ?: FeedbackDeviceMetrics()
                    map + (result.deviceAddress to existing.copy(
                        lastEchoRttMs = result.rttMs,
                        lastEchoOneWayMs = result.rttMs / 2
                    ))
                }
            }
            if (sessionLogger.isActive) {
                sessionLogger.logEchoPing(result)
            }
        }.launchIn(viewModelScope)

        // Collect feedback write results
        bleRepository.feedbackWriteResults.onEach { result ->
            _feedbackMetrics.update { map ->
                val existing = map[result.deviceAddress] ?: FeedbackDeviceMetrics()
                map + (result.deviceAddress to existing.copy(
                    lastWriteRttMs = result.rttMs,
                    lastWriteOneWayMs = result.rttMs / 2
                ))
            }
            if (sessionLogger.isActive) {
                sessionLogger.logFeedbackWrite(result)
            }
        }.launchIn(viewModelScope)

        // Collect packet loss events for logging
        viewModelScope.launch {
            // Monitor all trackers' loss events
            // We'll use a different approach: log in onImuSample when loss is detected
        }

        // Monitor device statuses for reconnect handling
        bleRepository.deviceStatuses.onEach { statuses ->
            for ((address, status) in statuses) {
                if (status == DeviceConnectionStatus.CONNECTED) {
                    packetLossTrackers[address]?.handleReconnect()
                    if (sessionLogger.isActive) {
                        sessionLogger.logEvent("BLE", "Device $address reconnected")
                    }
                } else if (status == DeviceConnectionStatus.DISCONNECTED) {
                    if (sessionLogger.isActive) {
                        sessionLogger.logEvent("BLE", "Device $address disconnected")
                    }
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun updateSensingMetrics(address: String, latencyTracker: LatencyTracker, packetLossTracker: PacketLossTracker) {
        val latency = latencyTracker.state.value
        val packetLoss = packetLossTracker.state.value
        val existing = _sensingMetrics.value[address] ?: SensingDeviceMetrics()
        _sensingMetrics.update {
            it + (address to existing.copy(latency = latency, packetLoss = packetLoss))
        }
    }

    // --- Scanning ---

    fun startScanning() = bleRepository.startScanning()
    fun stopScanning() = bleRepository.stopScanning()

    // --- Connection ---

    fun connectDevices(addresses: List<String>) {
        bleRepository.connectSelectedDevices(addresses)
    }

    fun disconnectDevice(address: String) = bleRepository.disconnectDevice(address)
    fun disconnectAll() = bleRepository.disconnectAll()
    fun retryConnection(address: String) = bleRepository.retryConnection(address)

    // --- Config ---

    fun setImuRate(address: String, rate: Int) {
        val current = _sensingMetrics.value[address] ?: SensingDeviceMetrics()
        _sensingMetrics.update { it + (address to current.copy(imuRateHz = rate)) }
        packetLossTrackers[address]?.expectedImuIntervalMs = 1000L / rate
        bleRepository.sendConfig(address, rate, current.tactileRateHz)
        if (sessionLogger.isActive) {
            sessionLogger.logEvent("CONFIG", "IMU rate $rate Hz for $address")
            updateSessionConfig()
        }
    }

    fun setTactileRate(address: String, rate: Int) {
        val current = _sensingMetrics.value[address] ?: SensingDeviceMetrics()
        _sensingMetrics.update { it + (address to current.copy(tactileRateHz = rate)) }
        bleRepository.sendConfig(address, current.imuRateHz, rate)
        if (sessionLogger.isActive) {
            sessionLogger.logEvent("CONFIG", "Tactile rate $rate Hz for $address")
            updateSessionConfig()
        }
    }

    fun setRttPingInterval(address: String, intervalSec: Int) {
        // Update metrics for whichever device type this is
        if (_sensingMetrics.value.containsKey(address) || connectedDevices.value.any { it.address == address && it.type == DeviceType.SENSING }) {
            val current = _sensingMetrics.value[address] ?: SensingDeviceMetrics()
            _sensingMetrics.update { it + (address to current.copy(rttPingIntervalSec = intervalSec)) }
        }
        if (_feedbackMetrics.value.containsKey(address) || connectedDevices.value.any { it.address == address && it.type == DeviceType.FEEDBACK }) {
            val current = _feedbackMetrics.value[address] ?: FeedbackDeviceMetrics()
            _feedbackMetrics.update { it + (address to current.copy(rttPingIntervalSec = intervalSec)) }
        }

        // Cancel existing ping job
        pingJobs[address]?.cancel()
        pingJobs.remove(address)

        if (intervalSec > 0) {
            pingJobs[address] = viewModelScope.launch {
                while (true) {
                    val seq = pingSeqCounter.getAndIncrement()
                    bleRepository.sendEchoPing(address, seq)
                    delay(intervalSec * 1000L)
                }
            }
        }

        if (sessionLogger.isActive) {
            sessionLogger.logEvent("CONFIG", "RTT ping interval ${intervalSec}s for $address")
            updateSessionConfig()
        }
    }

    // --- Motor commands ---

    fun sendVibration(address: String, motorId: Int, durationMs: Int, count: Int, gapMs: Int, intensity: Int) {
        bleRepository.sendVibration(address, motorId, durationMs, count, gapMs, intensity)
    }

    fun stopVibration(address: String, motorId: Int = 0xFF) {
        bleRepository.stopVibration(address, motorId)
    }

    // --- Session ---

    fun startSession(): Boolean {
        val devices = connectedDevices.value
        if (devices.isEmpty()) return false
        val success = sessionLogger.startSession(devices)
        if (success) {
            _isSessionActive.value = true
            updateSessionConfig()

            // Start collecting packet loss events for logging
            packetLossTrackers.forEach { (_, tracker) ->
                tracker.lossEvents.onEach { event ->
                    sessionLogger.logPacketLossEvent(event)
                }.launchIn(viewModelScope)
            }
        }
        return success
    }

    fun startTimedSession(durationMs: Long = 120_000L): Boolean {
        val success = startSession()
        if (success) {
            _sessionRemainingMs.value = durationMs
            timedSessionJob = viewModelScope.launch {
                var remaining = durationMs
                while (remaining > 0) {
                    delay(1000L)
                    remaining -= 1000L
                    _sessionRemainingMs.value = remaining.coerceAtLeast(0)
                }
                stopSession()
            }
        }
        return success
    }

    fun stopSession() {
        timedSessionJob?.cancel()
        timedSessionJob = null
        _sessionRemainingMs.value = null
        sessionLogger.stopSession()
        _isSessionActive.value = false
    }

    private fun updateSessionConfig() {
        val imuRates = _sensingMetrics.value.mapValues { it.value.imuRateHz }
        val tactileRates = _sensingMetrics.value.mapValues { it.value.tactileRateHz }
        val pingIntervals = _sensingMetrics.value.mapValues { it.value.rttPingIntervalSec }
        sessionLogger.updateConfig(imuRates, tactileRates, pingIntervals)
    }

    override fun onCleared() {
        super.onCleared()
        pingJobs.values.forEach { it.cancel() }
        if (sessionLogger.isActive) {
            sessionLogger.stopSession()
        }
        bleRepository.disconnectAll()
    }
}
