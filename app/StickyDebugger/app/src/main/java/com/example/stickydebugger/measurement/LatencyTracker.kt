package com.example.stickydebugger.measurement

import com.example.stickydebugger.data.EchoPingResult
import com.example.stickydebugger.data.FeedbackWriteResult
import com.example.stickydebugger.data.ImuSample
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Per-device latency measurement state.
 */
data class LatencyState(
    val minOffset: Long = Long.MAX_VALUE,
    val currentOffset: Long = 0,
    val currentJitter: Long = 0,
    val lastSensingRttMs: Long? = null,
    val lastSensingOneWayMs: Long? = null,
    val lastFeedbackRttMs: Long? = null,
    val lastFeedbackOneWayMs: Long? = null,
    val sampleCount: Long = 0
)

/**
 * Tracks latency for a single device using the min-offset method.
 *
 * For every IMU sample: offset = phoneArrivalTime - firmwareTimestamp.
 * The minimum offset over a sliding window approximates the best-case one-way latency.
 * Jitter = current offset - minimum offset.
 *
 * Also tracks RTT ping results (sensing) and write-with-response RTT (feedback).
 */
class LatencyTracker(
    private val windowDurationMs: Long = 60_000L
) {
    private val _state = MutableStateFlow(LatencyState())
    val state: StateFlow<LatencyState> = _state.asStateFlow()

    // Sliding window of (offset, timestampMs) for min tracking
    private val offsetWindow = ArrayDeque<Pair<Long, Long>>()
    private var currentMinOffset = Long.MAX_VALUE
    private var sampleCount = 0L

    /**
     * Process an IMU sample for min-offset latency tracking.
     */
    fun onImuSample(sample: ImuSample) {
        val offset = sample.receivedMonotonicMs - sample.fwTimestampMs
        val now = sample.receivedMonotonicMs
        sampleCount++

        // Add to window
        offsetWindow.addLast(offset to now)

        // Evict expired entries
        while (offsetWindow.isNotEmpty() && (now - offsetWindow.first().second) > windowDurationMs) {
            offsetWindow.removeFirst()
        }

        // Recompute min if needed (the evicted entry might have been the minimum)
        if (offset <= currentMinOffset) {
            currentMinOffset = offset
        } else if (offsetWindow.isNotEmpty()) {
            // Check if current min was evicted
            currentMinOffset = offsetWindow.minOf { it.first }
        }

        val jitter = offset - currentMinOffset

        _state.value = _state.value.copy(
            minOffset = currentMinOffset,
            currentOffset = offset,
            currentJitter = jitter,
            sampleCount = sampleCount
        )
    }

    /**
     * Process an RTT echo ping result from a sensing sticky.
     */
    fun onEchoPingResult(result: EchoPingResult) {
        _state.value = _state.value.copy(
            lastSensingRttMs = result.rttMs,
            lastSensingOneWayMs = result.rttMs / 2
        )
    }

    /**
     * Process a feedback write-with-response RTT result.
     */
    fun onFeedbackWriteResult(result: FeedbackWriteResult) {
        _state.value = _state.value.copy(
            lastFeedbackRttMs = result.rttMs,
            lastFeedbackOneWayMs = result.rttMs / 2
        )
    }

    fun reset() {
        offsetWindow.clear()
        currentMinOffset = Long.MAX_VALUE
        sampleCount = 0
        _state.value = LatencyState()
    }
}
