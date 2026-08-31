# CLAUDE.md - StickyDebugger BLE Characterization Tool

## Project Overview

StickyDebugger is a **BLE characterization tool** for the Sensorimotor Stickies project. It measures end-to-end latency and packet loss across varying numbers of sensing and feedback stickies, logging all data to CSV for academic paper reporting.

**End-to-end latency = sensing RTT/2 + app processing + feedback write RTT/2**

**Role in the project:** Technical characterization companion to the main **SensorimotorStickies** app (`../SensorimotorStickies/`). This app focuses on BLE performance measurement; the SensorimotorStickies app handles rehabilitation sessions, metrics, and feedback policies.

---

## Tech Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Language | Kotlin | 2.0.21 |
| UI Framework | Jetpack Compose | BOM 2024.02.01 |
| Compile SDK | Android 14 | 34 |
| Min SDK | Android 8.0 | 26 |
| BLE Library | Nordic ble-ktx | 2.7.1 |
| BLE Scanner | Nordic support.v18.scanner | 1.6.0 |
| Serialization | kotlinx-serialization-json | 1.6.3 |
| Navigation | navigation-compose | 2.7.7 |
| Build System | Gradle Kotlin DSL | AGP 8.13.1 |

---

## Project Structure

```
app/src/main/java/com/example/stickydebugger/
├── MainActivity.kt                    # Entry point, NavHost (scanner → dashboard)
├── ble/
│   ├── BleConstants.kt                # All UUIDs (sensing + feedback + echo)
│   ├── BleRepository.kt              # Multi-device BLE management, auto-reconnect
│   ├── SensingBleManager.kt          # Sensing sticky: IMU/tactile streaming + echo ping
│   ├── FeedbackBleManager.kt         # Feedback sticky: motor commands with write-with-response RTT
│   └── DataParser.kt                 # Binary frame parser (batched IMU + tactile)
├── data/
│   └── Models.kt                      # DeviceType, DeviceConnectionStatus, ImuSample,
│                                       # TactileSample, EchoPingResult, FeedbackWriteResult,
│                                       # PacketLossEvent, StickyDevice
├── measurement/
│   ├── LatencyTracker.kt             # Per-device: min-offset (sliding window), RTT ping, feedback RTT
│   └── PacketLossTracker.kt          # Per-device: gap detection, Hz tracking, loss events
├── logging/
│   ├── LogManager.kt                 # Session directory creation in Documents/StickyDebugger/
│   ├── CsvWriters.kt                 # Thread-safe CSV writers (6 file types)
│   └── SessionLogger.kt             # Orchestrator: starts/stops session, routes data to writers
├── viewmodel/
│   └── CharacterizationViewModel.kt  # Central ViewModel: BLE + measurement + logging
└── ui/
    ├── NewScannerScreen.kt           # Multi-device scanner with type badges, checkbox selection
    ├── DashboardScreen.kt            # Per-device cards: metrics, config, vibration controls,
    │                                 # collapsible live IMU/tactile visualization
    ├── components/
    │   ├── ImuLineChart.kt           # Live X/Y/Z accel + gyro line chart (Canvas, no library)
    │   └── TactileHeatmap.kt         # 8x8 tactile grayscale heatmap (Canvas, no library)
    └── theme/ [unchanged]
```

Visualization is intentionally dependency-free — plain Compose `Canvas` drawing, styled to match
the SensorimotorStickies app's calibration charts (same colors, same technique). No charting
library is used; an earlier `MPAndroidChart` dependency was removed as dead weight since it was
never wired up.

---

## Architecture

### MVVM, single activity, no DI framework

```
UI (Compose Screens)
    │ collectAsState()
    ▼
CharacterizationViewModel
    │ owns all singletons
    ├── BleRepository (multi-device BLE)
    ├── LatencyTracker per device
    ├── PacketLossTracker per device
    └── SessionLogger (CSV logging)
        │
        ▼
    BLE Layer (SensingBleManager / FeedbackBleManager)
```

### Navigation
1. `"scanner"` → NewScannerScreen (start destination)
2. `"dashboard"` → DashboardScreen

---

## Latency Measurement

### Sensing Latency (two methods)

**Min-offset (continuous, no FW change):**
- Every IMU sample: `offset = phoneElapsedRealtime - firmwareTimestamp`
- Sliding window minimum (~60s) tracks best-case latency floor
- Per-sample `jitter = offset - minOffset`
- Useful for comparing configurations; not absolute

**RTT ping (periodic, requires firmware echo characteristic):**
- App writes `[u16 seq, u16 reserved]` to echo characteristic
- Firmware immediately notifies back the same payload
- App measures `RTT = recvTime - sendTime`, one-way ≈ RTT/2
- Controlled by app toggle: off / 1s / 3s / 5s interval
- Echo UUID: `00010004-7374-6963-6b79-535449434b59`

### Feedback Latency

- Motor commands use `WRITE_TYPE_DEFAULT` (write-with-response)
- Measures time from write initiation to BLE ACK callback
- One-way ≈ RTT/2
- No firmware change needed

---

## BLE Protocol

### UUIDs

Base pattern: `XXXXXXXX-7374-6963-6b79-535449434b59` ("stickySTICKY")

```
Sensing Service:     00010000-...
  Capabilities:      00010001-...  [Read, 1 byte — bit 0: tactile]
  Sensor Data:       00010002-...  [Notify, variable batched frames]
  Config:            00010003-...  [Write, 2 bytes — imu_hz, tactile_hz]
  Echo:              00010004-...  [Write-no-response + Notify, RTT ping]

Feedback Service:    00020000-...
  Motor Command:     00020001-...  [Write-with-response, 2 or 8 bytes]
```

### Auto-Reconnect

Exponential backoff: 2s → 4s → 8s → 16s → 16s, max 5 attempts, 10s timeout each. Per-device status tracking via `DeviceConnectionStatus` enum. Intentional disconnects skip auto-reconnect. Identity checks prevent stale managers from clobbering new connections.

---

## CSV Logging

Sessions saved to `Documents/StickyDebugger/{yyyy-MM-dd'T'HH-mm-ss}/`

| File | Columns | Rate |
|------|---------|------|
| `imu_stream.csv` | device_address, fw_timestamp_ms, phone_arrival_ms, offset_ms, min_offset_ms, jitter_ms, ax, ay, az, wx, wy, wz | 100 Hz per device |
| `tactile_stream.csv` | device_address, fw_timestamp_ms, phone_arrival_ms, offset_ms, p0...p63 | 30 Hz per device |
| `packet_loss.csv` | device_address, fw_timestamp_ms, gap_ms, estimated_lost, cumulative_lost | Per gap event |
| `sensing_rtt.csv` | device_address, send_ms, recv_ms, rtt_ms, one_way_est_ms, echo_seq | Per ping |
| `feedback_rtt.csv` | device_address, send_ms, ack_ms, rtt_ms, one_way_est_ms, command_type | Per command |
| `events.csv` | timestamp_ms, elapsed_ms, event_type, details | Sparse |
| `config.json` | Devices, sample rates, ping intervals, session timing | Once |

Requires `MANAGE_EXTERNAL_STORAGE` permission.

---

## Build & Run

### Prerequisites
- Android Studio, SDK 34, JDK 8+
- Physical Android device (BLE required)

### Tool Paths
```bash
/Users/catyu/Library/Android/sdk/platform-tools/adb
/Users/catyu/Library/Android/sdk/platform-tools/adb -s 5A221JEBF13564 <command>
```

### Commands
```bash
./gradlew assembleDebug       # Build debug APK
./gradlew installDebug        # Install on connected device
```

### Pull logged data
```bash
/Users/catyu/Library/Android/sdk/platform-tools/adb -s 5A221JEBF13564 pull \
  /storage/emulated/0/Documents/StickyDebugger/ /tmp/stickydebugger_logs/
```

---

## Relationship to Other Components

| Component | Location | Relationship |
|-----------|----------|-------------|
| **SensorimotorStickies app** | `../SensorimotorStickies/` | Main rehab app. BLE layer patterns (reconnect, motor protocol) adapted from here. |
| **Sensing firmware** | `../../firmware/sensing_firmware/` | Streams IMU + tactile. Echo characteristic for RTT pings. |
| **Feedback firmware** | `../../firmware/feedback_firmware/` | Receives motor commands. Write-with-response for RTT. |
| **Data collection scripts** | `../../data_collection/` | Python BLE scripts for latency testing (reference implementation). |
