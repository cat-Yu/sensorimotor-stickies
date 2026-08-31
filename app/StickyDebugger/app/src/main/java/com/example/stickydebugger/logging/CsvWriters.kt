package com.example.stickydebugger.logging

import android.util.Log
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter

private const val TAG = "CsvWriters"
private const val HIGH_VOLUME_FLUSH_INTERVAL = 500

/**
 * Thread-safe CSV writer base class with periodic flushing.
 */
abstract class CsvWriter(private val fileName: String, private val flushInterval: Int = HIGH_VOLUME_FLUSH_INTERVAL) {
    private var writer: BufferedWriter? = null
    private val lock = Any()
    private var rowCount = 0

    protected abstract val header: String

    fun open(dir: File) {
        synchronized(lock) {
            try {
                writer = BufferedWriter(FileWriter(File(dir, fileName)))
                writer?.write(header)
                writer?.newLine()
                rowCount = 0
            } catch (e: Exception) {
                Log.e(TAG, "Failed to open $fileName", e)
            }
        }
    }

    protected fun writeLine(line: String) {
        synchronized(lock) {
            try {
                writer?.write(line)
                writer?.newLine()
                rowCount++
                if (rowCount % flushInterval == 0) {
                    writer?.flush()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to write to $fileName", e)
            }
        }
    }

    fun close() {
        synchronized(lock) {
            try {
                writer?.flush()
                writer?.close()
                writer = null
            } catch (e: Exception) {
                Log.e(TAG, "Failed to close $fileName", e)
            }
        }
    }
}

/**
 * Logs IMU samples with latency tracking data.
 */
class ImuStreamWriter : CsvWriter("imu_stream.csv") {
    override val header = "device_address,fw_timestamp_ms,phone_arrival_ms,offset_ms,min_offset_ms,jitter_ms,ax,ay,az,wx,wy,wz"

    fun write(
        deviceAddress: String, fwTs: Long, phoneArrival: Long,
        offset: Long, minOffset: Long, jitter: Long,
        ax: Float, ay: Float, az: Float, wx: Float, wy: Float, wz: Float
    ) {
        writeLine("$deviceAddress,$fwTs,$phoneArrival,$offset,$minOffset,$jitter,%.4f,%.4f,%.4f,%.3f,%.3f,%.3f".format(ax, ay, az, wx, wy, wz))
    }
}

/**
 * Logs tactile samples with timing data.
 */
class TactileStreamWriter : CsvWriter("tactile_stream.csv") {
    override val header = "device_address,fw_timestamp_ms,phone_arrival_ms,offset_ms," +
            (0 until 64).joinToString(",") { "p$it" }

    fun write(deviceAddress: String, fwTs: Long, phoneArrival: Long, offset: Long, values: IntArray) {
        val cells = values.joinToString(",")
        writeLine("$deviceAddress,$fwTs,$phoneArrival,$offset,$cells")
    }
}

/**
 * Logs packet loss events.
 */
class PacketLossWriter : CsvWriter("packet_loss.csv", flushInterval = 1) {
    override val header = "device_address,fw_timestamp_ms,gap_ms,estimated_lost,cumulative_lost,stream_type"

    fun write(deviceAddress: String, fwTs: Long, gapMs: Long, estimatedLost: Int, cumulativeLost: Int, streamType: String = "imu") {
        writeLine("$deviceAddress,$fwTs,$gapMs,$estimatedLost,$cumulativeLost,$streamType")
    }
}

/**
 * Logs sensing RTT echo ping results.
 */
class SensingRttWriter : CsvWriter("sensing_rtt.csv", flushInterval = 1) {
    override val header = "device_address,send_ms,recv_ms,rtt_ms,one_way_est_ms,echo_seq"

    fun write(deviceAddress: String, sendMs: Long, recvMs: Long, rttMs: Long, echoSeq: Int) {
        writeLine("$deviceAddress,$sendMs,$recvMs,$rttMs,${rttMs / 2},$echoSeq")
    }
}

/**
 * Logs feedback write-with-response RTT results.
 */
class FeedbackRttWriter : CsvWriter("feedback_rtt.csv", flushInterval = 1) {
    override val header = "device_address,send_ms,ack_ms,rtt_ms,one_way_est_ms,command_type"

    fun write(deviceAddress: String, sendMs: Long, ackMs: Long, rttMs: Long, commandType: String) {
        writeLine("$deviceAddress,$sendMs,$ackMs,$rttMs,${rttMs / 2},$commandType")
    }
}

/**
 * Logs events (session start/stop, BLE connect/disconnect, config changes).
 */
class EventWriter : CsvWriter("events.csv", flushInterval = 1) {
    override val header = "timestamp_ms,elapsed_ms,event_type,details"

    fun write(timestampMs: Long, elapsedMs: Long, eventType: String, details: String) {
        val safeDetails = details.replace(",", ";").replace("\n", " ")
        writeLine("$timestampMs,$elapsedMs,$eventType,$safeDetails")
    }
}
