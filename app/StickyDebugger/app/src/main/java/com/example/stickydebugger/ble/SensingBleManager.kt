package com.example.stickydebugger.ble

import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.example.stickydebugger.data.EchoPingResult
import com.example.stickydebugger.data.ImuSample
import com.example.stickydebugger.data.TactileSample
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import no.nordicsemi.android.ble.BleManager
import java.nio.ByteBuffer
import java.nio.ByteOrder

class SensingBleManager(
    context: Context,
    private val externalScope: CoroutineScope
) : BleManager(context) {

    companion object {
        private const val TAG = "SensingBLE"
    }

    private var dataCharacteristic: BluetoothGattCharacteristic? = null
    private var tactileDataCharacteristic: BluetoothGattCharacteristic? = null
    private var configCharacteristic: BluetoothGattCharacteristic? = null
    private var capsCharacteristic: BluetoothGattCharacteristic? = null
    private var echoCharacteristic: BluetoothGattCharacteristic? = null

    private val _rawDataFlow = MutableSharedFlow<ByteArray>(extraBufferCapacity = 64)

    private val _imuSamples = MutableSharedFlow<ImuSample>(extraBufferCapacity = 256)
    val imuSamples: SharedFlow<ImuSample> = _imuSamples.asSharedFlow()

    private val _tactileSamples = MutableSharedFlow<TactileSample>(extraBufferCapacity = 64)
    val tactileSamples: SharedFlow<TactileSample> = _tactileSamples.asSharedFlow()

    private val _echoPingResults = MutableSharedFlow<EchoPingResult>(extraBufferCapacity = 16)
    val echoPingResults: SharedFlow<EchoPingResult> = _echoPingResults.asSharedFlow()

    /** Tracks the monotonic time when an echo ping was sent, keyed by sequence number. */
    private val pendingPings = mutableMapOf<Int, Long>()

    /** Device address, set after connection for tagging samples. */
    var deviceAddress: String = ""

    /** Whether the firmware reported a tactile patch connected. */
    var hasTactile: Boolean = false
        private set

    override fun getMinLogPriority(): Int = Log.DEBUG
    override fun log(priority: Int, message: String) {
        Log.println(priority, TAG, message)
    }

    override fun getGattCallback(): BleManagerGattCallback = GattCallback()

    private inner class GattCallback : BleManagerGattCallback() {

        override fun isRequiredServiceSupported(gatt: BluetoothGatt): Boolean {
            val service = gatt.getService(BleConstants.SENSING_SERVICE_UUID)
            dataCharacteristic = service?.getCharacteristic(BleConstants.SENSING_DATA_UUID)
            tactileDataCharacteristic = service?.getCharacteristic(BleConstants.SENSING_TACTILE_DATA_UUID)
            configCharacteristic = service?.getCharacteristic(BleConstants.SENSING_CONFIG_UUID)
            capsCharacteristic = service?.getCharacteristic(BleConstants.SENSING_CAPABILITIES_UUID)
            echoCharacteristic = service?.getCharacteristic(BleConstants.SENSING_ECHO_UUID)
            Log.d(TAG, "Service discovery: data=${dataCharacteristic != null}, " +
                    "tactile=${tactileDataCharacteristic != null}, " +
                    "config=${configCharacteristic != null}, caps=${capsCharacteristic != null}, " +
                    "echo=${echoCharacteristic != null}")
            return dataCharacteristic != null
        }

        override fun initialize() {
            requestMtu(247).enqueue()
            requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH).enqueue()

            // Read capabilities
            capsCharacteristic?.let { char ->
                readCharacteristic(char)
                    .with { _, data ->
                        val flags = data.value?.firstOrNull()?.toInt()?.and(0xFF) ?: 0
                        hasTactile = (flags and 0x01) != 0
                        Log.d(TAG, "Capabilities: flags=0x${flags.toString(16)}, hasTactile=$hasTactile")
                    }
                    .enqueue()
            }

            // Send default config: 100 Hz IMU, 30 Hz tactile
            sendConfig(100, 30)

            // Subscribe to IMU data notifications
            setNotificationCallback(dataCharacteristic)
                .with { _, data ->
                    val bytes = data.value ?: return@with
                    val receivedMs = SystemClock.elapsedRealtime()
                    val samples = DataParser.parseImu(bytes, deviceAddress, receivedMs)
                    for (imu in samples) {
                        _imuSamples.tryEmit(imu)
                    }
                    _rawDataFlow.tryEmit(bytes)
                }
            enableNotifications(dataCharacteristic).enqueue()

            // Subscribe to tactile data notifications (if characteristic exists)
            tactileDataCharacteristic?.let { char ->
                setNotificationCallback(char)
                    .with { _, data ->
                        val bytes = data.value ?: return@with
                        val receivedMs = SystemClock.elapsedRealtime()
                        DataParser.parseTactile(bytes, deviceAddress, receivedMs)?.let {
                            _tactileSamples.tryEmit(it)
                        }
                    }
                enableNotifications(char).enqueue()
            }

            // Subscribe to echo notifications (if characteristic exists)
            // Firmware echoes back the exact payload we sent: [u16 seq, u16 reserved]
            echoCharacteristic?.let { char ->
                setNotificationCallback(char)
                    .with { _, data ->
                        val recvMs = SystemClock.elapsedRealtime()
                        val bytes = data.value ?: return@with
                        if (bytes.size >= 4) {
                            val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
                            val echoSeq = buf.short.toInt() and 0xFFFF
                            val sendMs = pendingPings.remove(echoSeq)
                            if (sendMs != null) {
                                val rttMs = recvMs - sendMs
                                _echoPingResults.tryEmit(
                                    EchoPingResult(deviceAddress, sendMs, recvMs, rttMs, 0L, echoSeq)
                                )
                            }
                        }
                    }
                enableNotifications(char).enqueue()
            }
        }

        override fun onServicesInvalidated() {
            dataCharacteristic = null
            tactileDataCharacteristic = null
            configCharacteristic = null
            capsCharacteristic = null
            echoCharacteristic = null
        }
    }

    fun sendConfig(imuRateHz: Int, tactileRateHz: Int) {
        val char = configCharacteristic
        if (char == null) {
            Log.w(TAG, "sendConfig: configCharacteristic is null")
            return
        }
        Log.d(TAG, "sendConfig: imu=${imuRateHz}Hz, tactile=${tactileRateHz}Hz")
        val payload = byteArrayOf(imuRateHz.toByte(), tactileRateHz.toByte())
        writeCharacteristic(char, payload, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
            .with { _, _ -> Log.d(TAG, "Config sent: imu=${imuRateHz}Hz, tactile=${tactileRateHz}Hz") }
            .fail { _, status -> Log.e(TAG, "Config write failed, status: $status") }
            .enqueue()
    }

    /**
     * Sends an echo ping for RTT measurement.
     * The firmware should immediately notify back with its timestamp.
     */
    fun writeEchoPing(seq: Int) {
        val char = echoCharacteristic
        if (char == null) {
            Log.w(TAG, "writeEchoPing: echoCharacteristic is null (firmware may not support echo)")
            return
        }
        val sendMs = SystemClock.elapsedRealtime()
        pendingPings[seq] = sendMs
        val payload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            .putShort(seq.toShort())
            .putShort(0) // reserved
            .array()
        writeCharacteristic(char, payload, BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE)
            .fail { _, status ->
                Log.e(TAG, "Echo ping write failed, status: $status")
                pendingPings.remove(seq)
            }
            .enqueue()
    }

    /** Whether the echo characteristic was discovered (firmware supports RTT pings). */
    val supportsEcho: Boolean get() = echoCharacteristic != null
}
