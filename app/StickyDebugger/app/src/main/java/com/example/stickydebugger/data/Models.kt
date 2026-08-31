package com.example.stickydebugger.data

import android.bluetooth.BluetoothDevice

/** Type of BLE sticky device */
enum class DeviceType { SENSING, FEEDBACK }

/** Per-device BLE connection status */
enum class DeviceConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED,
    RECONNECTING,
    FAILED
}

/** Discovered or connected BLE sticky device */
data class StickyDevice(
    val device: BluetoothDevice,
    val name: String,
    val address: String,
    val rssi: Int? = null,
    val type: DeviceType,
    val isConnected: Boolean = false
)

/** Single IMU sample from a sensing sticky */
data class ImuSample(
    val deviceAddress: String,
    val fwTimestampMs: Long,
    val receivedMonotonicMs: Long,
    val ax: Float,
    val ay: Float,
    val az: Float,
    val wx: Float,
    val wy: Float,
    val wz: Float
)

/** Single tactile frame from a sensing sticky */
data class TactileSample(
    val deviceAddress: String,
    val fwTimestampMs: Long,
    val receivedMonotonicMs: Long,
    val values: IntArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as TactileSample
        return deviceAddress == other.deviceAddress &&
                fwTimestampMs == other.fwTimestampMs &&
                values.contentEquals(other.values)
    }

    override fun hashCode(): Int {
        var result = deviceAddress.hashCode()
        result = 31 * result + fwTimestampMs.hashCode()
        result = 31 * result + values.contentHashCode()
        return result
    }
}

/** Result of an RTT echo ping to a sensing sticky */
data class EchoPingResult(
    val deviceAddress: String,
    val sendMs: Long,
    val recvMs: Long,
    val rttMs: Long,
    val fwEchoTs: Long,
    val echoSeq: Int
)

/** Result of a write-with-response motor command to a feedback sticky */
data class FeedbackWriteResult(
    val deviceAddress: String,
    val sendMs: Long,
    val ackMs: Long,
    val rttMs: Long,
    val commandType: String
)

/** A detected packet loss gap event */
data class PacketLossEvent(
    val deviceAddress: String,
    val fwTimestampMs: Long,
    val gapMs: Long,
    val estimatedLost: Int,
    val cumulativeLost: Int,
    val streamType: String = "imu"  // "imu" or "tactile"
)
