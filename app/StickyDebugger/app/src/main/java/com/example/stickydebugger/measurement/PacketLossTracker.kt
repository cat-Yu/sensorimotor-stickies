package com.example.stickydebugger.measurement

import com.example.stickydebugger.data.ImuSample
import com.example.stickydebugger.data.PacketLossEvent
import com.example.stickydebugger.data.TactileSample
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * Per-device packet loss and sample rate tracking state.
 */
data class PacketLossState(
    val totalReceived: Int = 0,
    val totalLost: Int = 0,
    val lossRate: Float = 0f,
    val imuHz: Float = 0f,
    val tactileHz: Float = 0f,
    val tactileReceived: Int = 0,
    val tactileLost: Int = 0,
    val tactileLossRate: Float = 0f
)

/**
 * Tracks packet loss and sample rate for a single device.
 *
 * Detects gaps in firmware timestamps exceeding 1.5× the expected interval
 * and estimates the number of lost packets per gap.
 */
class PacketLossTracker(
    private val deviceAddress: String,
    expectedImuIntervalMs: Long = 10L,
    var expectedTactileIntervalMs: Long = 33L
) {
    private val _state = MutableStateFlow(PacketLossState())
    val state: StateFlow<PacketLossState> = _state.asStateFlow()

    private val _lossEvents = MutableSharedFlow<PacketLossEvent>(extraBufferCapacity = 64)
    val lossEvents: SharedFlow<PacketLossEvent> = _lossEvents.asSharedFlow()

    var expectedImuIntervalMs: Long = expectedImuIntervalMs
        set(value) {
            field = value
            // Reset tracking on rate change
            lastImuTs = -1L
            lastTactileTs = -1L
            imuIntervalRing.clear()
            tactileIntervalRing.clear()
        }

    private var lastImuTs: Long = -1L
    private var lastTactileTs: Long = -1L
    private val imuIntervalRing = ArrayDeque<Long>(12)
    private val tactileIntervalRing = ArrayDeque<Long>(12)
    private var totalReceived = 0
    private var totalLost = 0
    private var tactileReceived = 0
    private var tactileLost = 0

    /**
     * Process an IMU sample for packet loss and Hz tracking.
     */
    fun onImuSample(sample: ImuSample) {
        totalReceived++

        if (lastImuTs >= 0) {
            val delta = sample.fwTimestampMs - lastImuTs
            if (delta > 0) {
                // Hz tracking
                if (imuIntervalRing.size >= 10) imuIntervalRing.removeFirst()
                imuIntervalRing.addLast(delta)

                val imuHz = if (imuIntervalRing.size >= 2) {
                    (1000.0 / imuIntervalRing.average()).toFloat()
                } else 0f

                // Packet loss detection
                if (delta > expectedImuIntervalMs * 3 / 2) {
                    val missed = (delta.toDouble() / expectedImuIntervalMs).roundToInt() - 1
                    totalLost += missed
                    _lossEvents.tryEmit(
                        PacketLossEvent(deviceAddress, sample.fwTimestampMs, delta, missed, totalLost)
                    )
                }

                val lossRate = if (totalReceived + totalLost > 0) {
                    totalLost.toFloat() / (totalReceived + totalLost)
                } else 0f

                _state.value = _state.value.copy(
                    totalReceived = totalReceived,
                    totalLost = totalLost,
                    lossRate = lossRate,
                    imuHz = imuHz
                )
            }
        }
        lastImuTs = sample.fwTimestampMs
    }

    /**
     * Process a tactile sample for Hz tracking and packet loss detection.
     */
    fun onTactileSample(sample: TactileSample) {
        tactileReceived++

        if (lastTactileTs >= 0) {
            val delta = sample.fwTimestampMs - lastTactileTs
            if (delta > 0) {
                if (tactileIntervalRing.size >= 10) tactileIntervalRing.removeFirst()
                tactileIntervalRing.addLast(delta)

                val tactileHz = if (tactileIntervalRing.size >= 2) {
                    (1000.0 / tactileIntervalRing.average()).toFloat()
                } else 0f

                // Packet loss detection
                if (delta > expectedTactileIntervalMs * 3 / 2) {
                    val missed = (delta.toDouble() / expectedTactileIntervalMs).roundToInt() - 1
                    tactileLost += missed
                    _lossEvents.tryEmit(
                        PacketLossEvent(deviceAddress, sample.fwTimestampMs, delta, missed, tactileLost, "tactile")
                    )
                }

                val tactileLossRate = if (tactileReceived + tactileLost > 0) {
                    tactileLost.toFloat() / (tactileReceived + tactileLost)
                } else 0f

                _state.value = _state.value.copy(
                    tactileHz = tactileHz,
                    tactileReceived = tactileReceived,
                    tactileLost = tactileLost,
                    tactileLossRate = tactileLossRate
                )
            }
        }
        lastTactileTs = sample.fwTimestampMs
    }

    /**
     * Handle a BLE reconnection: reset timestamp tracking but accumulate loss count.
     */
    fun handleReconnect() {
        lastImuTs = -1L
        lastTactileTs = -1L
        imuIntervalRing.clear()
        tactileIntervalRing.clear()
    }

    fun reset() {
        lastImuTs = -1L
        lastTactileTs = -1L
        imuIntervalRing.clear()
        tactileIntervalRing.clear()
        totalReceived = 0
        totalLost = 0
        tactileReceived = 0
        tactileLost = 0
        _state.value = PacketLossState()
    }
}
