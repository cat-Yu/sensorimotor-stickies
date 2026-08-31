package com.example.stickydebugger.ble

import android.util.Log
import com.example.stickydebugger.data.ImuSample
import com.example.stickydebugger.data.TactileSample
import java.nio.ByteBuffer
import java.nio.ByteOrder

object DataParser {

    private const val TAG = "DataParser"
    private const val IMU_SAMPLE_BYTES = 16

    private var frameCount = 0

    /**
     * Parses a batched IMU data notification into ImuSample list.
     *
     * Packet layout:
     *   [0]    imu_sample_count (1-12)
     *   [1..]  IMU blocks (16 bytes each: accel×3 + gyro×3 + timestamp)
     */
    fun parseImu(
        data: ByteArray,
        deviceAddress: String,
        receivedMonotonicMs: Long
    ): List<ImuSample> {
        if (data.isEmpty()) return emptyList()

        val imuSampleCount = data[0].toInt() and 0xFF
        if (imuSampleCount == 0) return emptyList()

        val expectedSize = 1 + IMU_SAMPLE_BYTES * imuSampleCount
        if (data.size != expectedSize) {
            if (frameCount++ % 100 == 0) {
                Log.w(TAG, "Unexpected IMU packet size: ${data.size} (expected $expectedSize " +
                    "for $imuSampleCount samples)")
            }
            return emptyList()
        }

        if (frameCount++ % 100 == 0) {
            Log.d(TAG, "Frame #$frameCount: size=${data.size}, imuSamples=$imuSampleCount")
        }

        val results = ArrayList<ImuSample>(imuSampleCount)
        for (i in 0 until imuSampleCount) {
            val offset = 1 + i * IMU_SAMPLE_BYTES
            val buffer = ByteBuffer.wrap(data, offset, IMU_SAMPLE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
            val rawAx = buffer.short
            val rawAy = buffer.short
            val rawAz = buffer.short
            val rawWx = buffer.short
            val rawWy = buffer.short
            val rawWz = buffer.short
            val timestamp = buffer.int.toLong() and 0xFFFFFFFFL

            val ax = rawAx / 2048.0f     // ±16g range
            val ay = rawAy / 2048.0f
            val az = rawAz / 2048.0f
            val wx = rawWx / 16.384f     // ±2000 dps range
            val wy = rawWy / 16.384f
            val wz = rawWz / 16.384f

            results.add(ImuSample(deviceAddress, timestamp, receivedMonotonicMs, ax, ay, az, wx, wy, wz))
        }

        return results
    }

    /**
     * Parses a tactile data notification (fixed 68 bytes).
     *
     * Packet layout:
     *   [0-3]   timestamp_ms (uint32, LE)
     *   [4-67]  pressure[8][8] (uint8×64, row-major)
     */
    fun parseTactile(
        data: ByteArray,
        deviceAddress: String,
        receivedMonotonicMs: Long
    ): TactileSample? {
        if (data.size != 68) {
            Log.w(TAG, "Unexpected tactile packet size: ${data.size} (expected 68)")
            return null
        }

        val buffer = ByteBuffer.wrap(data, 0, 4).order(ByteOrder.LITTLE_ENDIAN)
        val timestamp = buffer.int.toLong() and 0xFFFFFFFFL
        val values = IntArray(64)
        for (i in 0 until 64) {
            values[i] = data[4 + i].toInt() and 0xFF
        }

        return TactileSample(deviceAddress, timestamp, receivedMonotonicMs, values)
    }

}
