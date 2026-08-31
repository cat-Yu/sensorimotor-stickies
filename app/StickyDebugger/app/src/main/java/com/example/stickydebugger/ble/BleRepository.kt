package com.example.stickydebugger.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.stickydebugger.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import no.nordicsemi.android.ble.BleManager
import no.nordicsemi.android.ble.ktx.state.ConnectionState
import no.nordicsemi.android.ble.ktx.stateAsFlow
import no.nordicsemi.android.support.v18.scanner.*

sealed class BleStatus {
    data object Available : BleStatus()
    data object BluetoothDisabled : BleStatus()
    data object PermissionDenied : BleStatus()
    data object NotSupported : BleStatus()
}

@SuppressLint("MissingPermission")
class BleRepository(
    private val context: Context,
    private val externalScope: CoroutineScope
) {

    companion object {
        private const val TAG = "BleRepository"
        private const val MAX_RECONNECT_ATTEMPTS = 5
        private const val BASE_RECONNECT_DELAY_MS = 2000L
        private const val RECONNECT_TIMEOUT_MS = 10_000L
        private const val SCAN_CYCLE_MS = 8_000L
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    // --- Public state ---

    private val _availableDevices = MutableStateFlow<List<StickyDevice>>(emptyList())
    val availableDevices: StateFlow<List<StickyDevice>> = _availableDevices.asStateFlow()

    private val _connectedDevices = MutableStateFlow<List<StickyDevice>>(emptyList())
    val connectedDevices: StateFlow<List<StickyDevice>> = _connectedDevices.asStateFlow()

    private val _deviceStatuses = MutableStateFlow<Map<String, DeviceConnectionStatus>>(emptyMap())
    val deviceStatuses: StateFlow<Map<String, DeviceConnectionStatus>> = _deviceStatuses.asStateFlow()

    private val _bleStatus = MutableStateFlow<BleStatus>(checkBleStatus())
    val bleStatus: StateFlow<BleStatus> = _bleStatus.asStateFlow()

    // --- Aggregated data flows ---

    private val _imuSamples = MutableSharedFlow<ImuSample>(extraBufferCapacity = 256)
    val imuSamples: SharedFlow<ImuSample> = _imuSamples.asSharedFlow()

    private val _tactileSamples = MutableSharedFlow<TactileSample>(extraBufferCapacity = 64)
    val tactileSamples: SharedFlow<TactileSample> = _tactileSamples.asSharedFlow()

    private val _echoPingResults = MutableSharedFlow<EchoPingResult>(extraBufferCapacity = 16)
    val echoPingResults: SharedFlow<EchoPingResult> = _echoPingResults.asSharedFlow()

    private val _feedbackWriteResults = MutableSharedFlow<FeedbackWriteResult>(extraBufferCapacity = 64)
    val feedbackWriteResults: SharedFlow<FeedbackWriteResult> = _feedbackWriteResults.asSharedFlow()

    // --- Internal managers ---

    private val sensingManagers = mutableMapOf<String, SensingBleManager>()
    private val feedbackManagers = mutableMapOf<String, FeedbackBleManager>()

    // --- Reconnection state ---

    private val knownDevices = mutableMapOf<String, BluetoothDevice>()
    private val knownStickies = mutableMapOf<String, StickyDevice>()
    private val intentionalDisconnects = mutableSetOf<String>()
    private val reconnectionJobs = mutableMapOf<String, Job>()

    // --- Scanner ---

    private val scanner = BluetoothLeScannerCompat.getScanner()
    private val deviceSeenThisCycle = mutableSetOf<String>()
    private var isScanning = false
    private var pruneJob: Job? = null

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val resolvedName = result.scanRecord?.deviceName ?: device.name ?: "Unknown"

            if (resolvedName.startsWith("STICKY", ignoreCase = true)) {
                deviceSeenThisCycle.add(device.address)

                // Auto-detect type from advertised service UUIDs, fall back to name
                val serviceUuids = result.scanRecord?.serviceUuids?.map { it.uuid } ?: emptyList()
                val detectedType = when {
                    serviceUuids.contains(BleConstants.SENSING_SERVICE_UUID) -> DeviceType.SENSING
                    serviceUuids.contains(BleConstants.FEEDBACK_SERVICE_UUID) -> DeviceType.FEEDBACK
                    resolvedName.contains("SENSE", ignoreCase = true) -> DeviceType.SENSING
                    resolvedName.contains("FEEDBACK", ignoreCase = true) -> DeviceType.FEEDBACK
                    else -> DeviceType.SENSING // default assumption
                }

                _availableDevices.update { list ->
                    val existing = list.find { it.address == device.address }
                    if (existing == null) {
                        list + StickyDevice(device, resolvedName, device.address, result.rssi, detectedType)
                    } else {
                        list.map {
                            if (it.address == device.address) it.copy(rssi = result.rssi, name = resolvedName, type = detectedType)
                            else it
                        }
                    }
                }
            }
        }
    }

    // --- BLE status ---

    fun checkBleStatus(): BleStatus {
        if (bluetoothAdapter == null) return BleStatus.NotSupported
        if (!bluetoothAdapter.isEnabled) return BleStatus.BluetoothDisabled
        val hasPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
        return if (hasPermissions) BleStatus.Available else BleStatus.PermissionDenied
    }

    fun refreshBleStatus() {
        _bleStatus.value = checkBleStatus()
    }

    // --- Scanning ---

    private fun buildScanSettings() = ScanSettings.Builder()
        .setLegacy(false)
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .setUseHardwareBatchingIfSupported(false)
        .build()

    fun startScanning() {
        _availableDevices.value = emptyList()
        deviceSeenThisCycle.clear()
        isScanning = true
        scanner.startScan(null, buildScanSettings(), scanCallback)
        startScanCycleJob()
    }

    fun stopScanning() {
        isScanning = false
        scanner.stopScan(scanCallback)
        pruneJob?.cancel()
        pruneJob = null
    }

    private fun startScanCycleJob() {
        pruneJob?.cancel()
        pruneJob = externalScope.launch {
            while (isScanning) {
                delay(SCAN_CYCLE_MS)
                if (!isScanning) break

                val seenAddresses = deviceSeenThisCycle.toSet()
                deviceSeenThisCycle.clear()

                val connectedAddresses = _connectedDevices.value
                    .filter { it.isConnected }
                    .map { it.address }
                    .toSet()

                val staleAddresses = _availableDevices.value
                    .map { it.address }
                    .filter { it !in seenAddresses && it !in connectedAddresses }
                    .toSet()

                if (staleAddresses.isNotEmpty()) {
                    Log.d(TAG, "Pruning ${staleAddresses.size} stale devices")
                    _availableDevices.update { list -> list.filter { it.address !in staleAddresses } }
                }

                scanner.stopScan(scanCallback)
                delay(100)
                if (isScanning) {
                    scanner.startScan(null, buildScanSettings(), scanCallback)
                }
            }
        }
    }

    // --- Connection management ---

    fun connectDevice(address: String) {
        val stickie = _availableDevices.value.find { it.address == address }
        if (stickie == null) {
            Log.e(TAG, "connectDevice: Device not found: $address")
            return
        }
        connectDeviceInternal(stickie)
    }

    fun connectSelectedDevices(addresses: List<String>) {
        addresses.forEach { connectDevice(it) }
    }

    private fun connectDeviceInternal(stickie: StickyDevice) {
        if (sensingManagers.containsKey(stickie.address) || feedbackManagers.containsKey(stickie.address)) {
            if (stickie.address in intentionalDisconnects) {
                Log.d(TAG, "Replacing stale manager for ${stickie.address}")
                sensingManagers.remove(stickie.address)
                feedbackManagers.remove(stickie.address)
            } else {
                Log.d(TAG, "Device ${stickie.address} already has active manager, skipping")
                return
            }
        }

        knownDevices[stickie.address] = stickie.device
        knownStickies[stickie.address] = stickie

        when (stickie.type) {
            DeviceType.SENSING -> {
                Log.d(TAG, "Creating SensingBleManager for ${stickie.address}")
                val manager = SensingBleManager(context, externalScope)
                manager.deviceAddress = stickie.address
                sensingManagers[stickie.address] = manager
                handleConnection(manager, stickie)
                manager.imuSamples.onEach { _imuSamples.emit(it) }.launchIn(externalScope)
                manager.tactileSamples.onEach { _tactileSamples.emit(it) }.launchIn(externalScope)
                manager.echoPingResults.onEach { _echoPingResults.emit(it) }.launchIn(externalScope)
            }
            DeviceType.FEEDBACK -> {
                Log.d(TAG, "Creating FeedbackBleManager for ${stickie.address}")
                val manager = FeedbackBleManager(context)
                manager.deviceAddress = stickie.address
                feedbackManagers[stickie.address] = manager
                handleConnection(manager, stickie)
                manager.feedbackWriteResults.onEach { _feedbackWriteResults.emit(it) }.launchIn(externalScope)
                manager.echoPingResults.onEach { _echoPingResults.emit(it) }.launchIn(externalScope)
            }
        }
    }

    private fun handleConnection(manager: BleManager, stickie: StickyDevice) {
        externalScope.launch {
            var everAttemptedConnection = false
            manager.stateAsFlow()
                .collect { state ->
                    Log.d(TAG, "Device ${stickie.address} state: $state")
                    when (state) {
                        is ConnectionState.Connecting -> {
                            everAttemptedConnection = true
                            _deviceStatuses.update { it + (stickie.address to DeviceConnectionStatus.CONNECTING) }
                            _connectedDevices.update {
                                if (it.any { d -> d.address == stickie.address }) it
                                else it + stickie.copy(isConnected = false)
                            }
                        }
                        is ConnectionState.Ready -> {
                            everAttemptedConnection = true
                            _deviceStatuses.update { it + (stickie.address to DeviceConnectionStatus.CONNECTED) }
                            _connectedDevices.update { list ->
                                val existing = list.find { it.address == stickie.address }
                                if (existing != null) {
                                    list.map { if (it.address == stickie.address) it.copy(isConnected = true) else it }
                                } else {
                                    list + stickie.copy(isConnected = true)
                                }
                            }
                        }
                        is ConnectionState.Disconnected -> {
                            if (everAttemptedConnection) {
                                val isActiveManager =
                                    (manager is SensingBleManager && sensingManagers[stickie.address] === manager) ||
                                    (manager is FeedbackBleManager && feedbackManagers[stickie.address] === manager)

                                if (isActiveManager) {
                                    if (manager is SensingBleManager) sensingManagers.remove(stickie.address)
                                    if (manager is FeedbackBleManager) feedbackManagers.remove(stickie.address)
                                }

                                if (stickie.address in intentionalDisconnects) {
                                    intentionalDisconnects.remove(stickie.address)
                                    if (isActiveManager) {
                                        _connectedDevices.update { list -> list.filter { it.address != stickie.address } }
                                        _deviceStatuses.update { it - stickie.address }
                                    }
                                } else if (isActiveManager) {
                                    _connectedDevices.update { list ->
                                        list.map { if (it.address == stickie.address) it.copy(isConnected = false) else it }
                                    }
                                    _deviceStatuses.update { it + (stickie.address to DeviceConnectionStatus.DISCONNECTED) }
                                    Log.w(TAG, "Device ${stickie.address} unexpectedly disconnected, starting reconnection")
                                    startReconnection(stickie.address)
                                }
                            }
                        }
                        else -> {
                            everAttemptedConnection = true
                        }
                    }
                }
        }
        manager.connect(stickie.device)
            .retry(3, 100)
            .useAutoConnect(false)
            .enqueue()
    }

    // --- Reconnection ---

    private fun startReconnection(address: String) {
        reconnectionJobs[address]?.cancel()

        val stickie = knownStickies[address]
        if (stickie == null) {
            Log.e(TAG, "startReconnection: No known device for $address")
            _deviceStatuses.update { it + (address to DeviceConnectionStatus.FAILED) }
            return
        }

        reconnectionJobs[address] = externalScope.launch {
            for (attempt in 1..MAX_RECONNECT_ATTEMPTS) {
                if (address in intentionalDisconnects) {
                    reconnectionJobs.remove(address)
                    return@launch
                }

                _deviceStatuses.update { it + (address to DeviceConnectionStatus.RECONNECTING) }
                Log.i(TAG, "Reconnection attempt $attempt/$MAX_RECONNECT_ATTEMPTS for $address")

                try {
                    connectDeviceInternal(stickie)
                    val result = withTimeoutOrNull(RECONNECT_TIMEOUT_MS) {
                        _deviceStatuses
                            .map { it[address] }
                            .first { it == DeviceConnectionStatus.CONNECTED || it == DeviceConnectionStatus.DISCONNECTED }
                    }
                    if (result == DeviceConnectionStatus.CONNECTED) {
                        Log.i(TAG, "Reconnection successful for $address on attempt $attempt")
                        reconnectionJobs.remove(address)
                        return@launch
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Reconnection attempt $attempt failed for $address", e)
                }

                val delayMs = BASE_RECONNECT_DELAY_MS * (1L shl (attempt - 1).coerceAtMost(3))
                delay(delayMs)
            }

            _deviceStatuses.update { it + (address to DeviceConnectionStatus.FAILED) }
            Log.w(TAG, "Reconnection failed after $MAX_RECONNECT_ATTEMPTS attempts for $address")
            reconnectionJobs.remove(address)
        }
    }

    fun retryConnection(address: String) {
        startReconnection(address)
    }

    // --- Device commands ---

    fun sendConfig(address: String, imuRateHz: Int, tactileRateHz: Int) {
        sensingManagers[address]?.sendConfig(imuRateHz, tactileRateHz)
            ?: Log.e(TAG, "sendConfig: No SensingBleManager for $address")
    }

    fun sendEchoPing(address: String, seq: Int) {
        // Try sensing manager first, then feedback manager
        val sensingMgr = sensingManagers[address]
        val feedbackMgr = feedbackManagers[address]
        when {
            sensingMgr != null -> sensingMgr.writeEchoPing(seq)
            feedbackMgr != null -> feedbackMgr.writeEchoPing(seq)
            else -> Log.e(TAG, "sendEchoPing: No manager for $address")
        }
    }

    fun sendVibration(
        address: String,
        motorId: Int = 0,
        durationMs: Int = 100,
        count: Int = 1,
        gapMs: Int = 0,
        intensity: Int = 255
    ) {
        feedbackManagers[address]?.playPattern(motorId, durationMs, count, gapMs, intensity)
            ?: Log.e(TAG, "sendVibration: No FeedbackBleManager for $address")
    }

    fun stopVibration(address: String, motorId: Int = 0xFF) {
        feedbackManagers[address]?.stopMotor(motorId)
            ?: Log.e(TAG, "stopVibration: No FeedbackBleManager for $address")
    }

    fun stopAllVibrations() {
        feedbackManagers.values.forEach { it.stopMotor(0xFF) }
    }

    /** Whether a device supports echo pings (firmware has echo characteristic). */
    fun supportsEcho(address: String): Boolean {
        return sensingManagers[address]?.supportsEcho
            ?: feedbackManagers[address]?.supportsEcho
            ?: false
    }

    // --- Disconnect ---

    fun disconnectDevice(address: String) {
        Log.d(TAG, "Disconnecting device (intentional): $address")
        intentionalDisconnects.add(address)
        reconnectionJobs[address]?.cancel()
        reconnectionJobs.remove(address)
        sensingManagers[address]?.disconnect()?.enqueue()
        feedbackManagers[address]?.disconnect()?.enqueue()
    }

    fun disconnectAll() {
        Log.d(TAG, "Disconnecting all devices (intentional)")
        sensingManagers.keys.forEach { intentionalDisconnects.add(it) }
        feedbackManagers.keys.forEach { intentionalDisconnects.add(it) }
        reconnectionJobs.values.forEach { it.cancel() }
        reconnectionJobs.clear()
        sensingManagers.values.forEach { it.disconnect().enqueue() }
        feedbackManagers.values.forEach { it.disconnect().enqueue() }
    }
}
