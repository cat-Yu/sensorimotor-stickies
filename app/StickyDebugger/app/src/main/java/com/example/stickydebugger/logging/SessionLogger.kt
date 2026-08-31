package com.example.stickydebugger.logging

import android.os.SystemClock
import android.util.Log
import com.example.stickydebugger.data.*
import com.example.stickydebugger.measurement.LatencyState
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

private const val TAG = "SessionLogger"

@Serializable
data class DeviceInfo(
    val address: String,
    val name: String,
    val type: String
)

@Serializable
data class CharacterizationConfig(
    val devices: List<DeviceInfo> = emptyList(),
    val imuRateHz: Map<String, Int> = emptyMap(),
    val tactileRateHz: Map<String, Int> = emptyMap(),
    val rttPingIntervalSec: Map<String, Int> = emptyMap(),
    val sessionStartMs: Long = 0,
    val sessionEndMs: Long = 0
)

/**
 * Orchestrates all CSV writers for a characterization session.
 */
class SessionLogger(private val logManager: LogManager) {

    private val imuWriter = ImuStreamWriter()
    private val tactileWriter = TactileStreamWriter()
    private val packetLossWriter = PacketLossWriter()
    private val sensingRttWriter = SensingRttWriter()
    private val feedbackRttWriter = FeedbackRttWriter()
    private val eventWriter = EventWriter()

    private var sessionDir: File? = null
    private var sessionStartMs = 0L
    private var sessionStartElapsed = 0L
    private var config = CharacterizationConfig()

    val isActive: Boolean get() = sessionDir != null

    fun startSession(devices: List<StickyDevice>): Boolean {
        val dir = logManager.initSessionDirectory()
        if (dir == null) {
            Log.e(TAG, "Failed to create session directory")
            return false
        }

        sessionDir = dir
        sessionStartMs = System.currentTimeMillis()
        sessionStartElapsed = SystemClock.elapsedRealtime()

        imuWriter.open(dir)
        tactileWriter.open(dir)
        packetLossWriter.open(dir)
        sensingRttWriter.open(dir)
        feedbackRttWriter.open(dir)
        eventWriter.open(dir)

        config = CharacterizationConfig(
            devices = devices.map { DeviceInfo(it.address, it.name, it.type.name) },
            sessionStartMs = sessionStartMs
        )
        writeConfig()

        logEvent("SESSION", "Session started with ${devices.size} devices")
        Log.d(TAG, "Session started in ${dir.absolutePath}")
        return true
    }

    fun stopSession() {
        if (!isActive) return

        config = config.copy(sessionEndMs = System.currentTimeMillis())
        writeConfig()

        logEvent("SESSION", "Session stopped")

        imuWriter.close()
        tactileWriter.close()
        packetLossWriter.close()
        sensingRttWriter.close()
        feedbackRttWriter.close()
        eventWriter.close()

        sessionDir = null
        Log.d(TAG, "Session stopped")
    }

    fun updateConfig(
        imuRateHz: Map<String, Int> = config.imuRateHz,
        tactileRateHz: Map<String, Int> = config.tactileRateHz,
        rttPingIntervalSec: Map<String, Int> = config.rttPingIntervalSec
    ) {
        config = config.copy(
            imuRateHz = imuRateHz,
            tactileRateHz = tactileRateHz,
            rttPingIntervalSec = rttPingIntervalSec
        )
        writeConfig()
    }

    fun logImuSample(sample: ImuSample, latencyState: LatencyState) {
        if (!isActive) return
        val offset = sample.receivedMonotonicMs - sample.fwTimestampMs
        imuWriter.write(
            sample.deviceAddress, sample.fwTimestampMs, sample.receivedMonotonicMs,
            offset, latencyState.minOffset, latencyState.currentJitter,
            sample.ax, sample.ay, sample.az, sample.wx, sample.wy, sample.wz
        )
    }

    fun logTactileSample(sample: TactileSample) {
        if (!isActive) return
        val offset = sample.receivedMonotonicMs - sample.fwTimestampMs
        tactileWriter.write(sample.deviceAddress, sample.fwTimestampMs, sample.receivedMonotonicMs, offset, sample.values)
    }

    fun logPacketLossEvent(event: PacketLossEvent) {
        if (!isActive) return
        packetLossWriter.write(event.deviceAddress, event.fwTimestampMs, event.gapMs, event.estimatedLost, event.cumulativeLost, event.streamType)
    }

    fun logEchoPing(result: EchoPingResult) {
        if (!isActive) return
        sensingRttWriter.write(result.deviceAddress, result.sendMs, result.recvMs, result.rttMs, result.echoSeq)
    }

    fun logFeedbackWrite(result: FeedbackWriteResult) {
        if (!isActive) return
        feedbackRttWriter.write(result.deviceAddress, result.sendMs, result.ackMs, result.rttMs, result.commandType)
    }

    fun logEvent(eventType: String, details: String) {
        if (!isActive) return
        val now = System.currentTimeMillis()
        val elapsed = SystemClock.elapsedRealtime() - sessionStartElapsed
        eventWriter.write(now, elapsed, eventType, details)
    }

    private fun writeConfig() {
        val dir = sessionDir ?: return
        try {
            val json = Json { prettyPrint = true; encodeDefaults = true }
            File(dir, "config.json").writeText(json.encodeToString(config))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to write config.json", e)
        }
    }
}
