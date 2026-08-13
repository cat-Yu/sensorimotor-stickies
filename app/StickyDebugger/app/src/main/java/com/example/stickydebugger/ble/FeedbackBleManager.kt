package com.example.stickydebugger.ble

import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.example.stickydebugger.data.EchoPingResult
import com.example.stickydebugger.data.FeedbackWriteResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import no.nordicsemi.android.ble.BleManager
import java.nio.ByteBuffer
import java.nio.ByteOrder

class FeedbackBleManager(context: Context) : BleManager(context) {

    companion object {
        private const val TAG = "FeedbackBLE"
    }

    private var motorCommandCharacteristic: BluetoothGattCharacteristic? = null
    private var echoCharacteristic: BluetoothGattCharacteristic? = null

    private val _feedbackWriteResults = MutableSharedFlow<FeedbackWriteResult>(extraBufferCapacity = 64)
    val feedbackWriteResults: SharedFlow<FeedbackWriteResult> = _feedbackWriteResults.asSharedFlow()

    private val _echoPingResults = MutableSharedFlow<EchoPingResult>(extraBufferCapacity = 16)
    val echoPingResults: SharedFlow<EchoPingResult> = _echoPingResults.asSharedFlow()

    /** Tracks the monotonic time when an echo ping was sent, keyed by sequence number. */
    private val pendingPings = mutableMapOf<Int, Long>()

    /** Device address, set after connection for tagging results. */
    var deviceAddress: String = ""

    override fun getMinLogPriority(): Int = Log.DEBUG
    override fun log(priority: Int, message: String) {
        Log.println(priority, TAG, message)
    }

    override fun getGattCallback(): BleManagerGattCallback = FeedbackGattCallback()

    private inner class FeedbackGattCallback : BleManagerGattCallback() {
        override fun isRequiredServiceSupported(gatt: BluetoothGatt): Boolean {
            val service = gatt.getService(BleConstants.FEEDBACK_SERVICE_UUID)
            motorCommandCharacteristic = service?.getCharacteristic(BleConstants.MOTOR_COMMAND_UUID)
            echoCharacteristic = service?.getCharacteristic(BleConstants.FEEDBACK_ECHO_UUID)
            Log.d(TAG, "Service discovery: motor=${motorCommandCharacteristic != null}, echo=${echoCharacteristic != null}")
            return motorCommandCharacteristic != null
        }

        override fun initialize() {
            requestMtu(247).enqueue()
            requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH).enqueue()

            // Subscribe to echo notifications (if characteristic exists)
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

            Log.d(TAG, "FeedbackBleManager initialized")
        }

        override fun onServicesInvalidated() {
            motorCommandCharacteristic = null
            echoCharacteristic = null
        }
    }

    /**
     * Stops a motor. Uses write-with-response so the ACK timing feeds feedback RTT measurement.
     */
    fun stopMotor(motorId: Int = 0xFF) {
        val characteristic = motorCommandCharacteristic ?: return
        val payload = byteArrayOf(0x00, motorId.toByte())
        val sendMs = SystemClock.elapsedRealtime()
        writeCharacteristic(characteristic, payload, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
            .done { emitFeedbackWriteResult(sendMs, "STOP") }
            .fail { _, status -> Log.e(TAG, "Stop failed, status: $status") }
            .enqueue()
    }

    /**
     * Plays a vibration pattern. Uses write-with-response so the ACK timing feeds feedback RTT
     * measurement (time from write initiation to BLE ACK callback, one-way ≈ RTT/2).
     */
    fun playPattern(
        motorId: Int = 0,
        durationMs: Int = 100,
        count: Int = 1,
        gapMs: Int = 0,
        intensity: Int = 255
    ) {
        val characteristic = motorCommandCharacteristic ?: return
        val buffer = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put(0x01.toByte())
        buffer.put(motorId.toByte())
        buffer.putShort(durationMs.toShort())
        buffer.put(count.toByte())
        buffer.putShort(gapMs.toShort())
        buffer.put(intensity.toByte())

        val sendMs = SystemClock.elapsedRealtime()
        writeCharacteristic(characteristic, buffer.array(), BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
            .done { emitFeedbackWriteResult(sendMs, "PLAY") }
            .fail { _, status -> Log.e(TAG, "Play failed, status: $status") }
            .enqueue()
    }

    private fun emitFeedbackWriteResult(sendMs: Long, commandType: String) {
        val ackMs = SystemClock.elapsedRealtime()
        _feedbackWriteResults.tryEmit(
            FeedbackWriteResult(deviceAddress, sendMs, ackMs, ackMs - sendMs, commandType)
        )
    }

    fun buzz() {
        playPattern(motorId = 0, durationMs = 400, count = 1, gapMs = 0, intensity = 255)
    }

    /**
     * Sends an echo ping for RTT measurement.
     * Uses write-without-response + notification echo (same as sensing echo).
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
