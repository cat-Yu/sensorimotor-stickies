package com.example.stickydebugger.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stickydebugger.data.*
import com.example.stickydebugger.measurement.LatencyState
import com.example.stickydebugger.ui.components.ImuChannel
import com.example.stickydebugger.ui.components.ImuLineChart
import com.example.stickydebugger.ui.components.TactileHeatmap
import com.example.stickydebugger.ui.theme.ChartColorX
import com.example.stickydebugger.ui.theme.ChartColorY
import com.example.stickydebugger.ui.theme.ChartColorZ
import com.example.stickydebugger.viewmodel.CharacterizationViewModel
import com.example.stickydebugger.viewmodel.FeedbackDeviceMetrics
import com.example.stickydebugger.viewmodel.SensingDeviceMetrics
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: CharacterizationViewModel) {
    val connectedDevices by viewModel.connectedDevices.collectAsState()
    val deviceStatuses by viewModel.deviceStatuses.collectAsState()
    val sensingMetrics by viewModel.sensingMetrics.collectAsState()
    val feedbackMetrics by viewModel.feedbackMetrics.collectAsState()
    val imuHistory by viewModel.imuHistory.collectAsState()
    val liveTactileMatrix by viewModel.liveTactileMatrix.collectAsState()
    val isSessionActive by viewModel.isSessionActive.collectAsState()
    val sessionRemainingMs by viewModel.sessionRemainingMs.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    if (isSessionActive) {
                        val remaining = sessionRemainingMs
                        if (remaining != null) {
                            val min = remaining / 60000
                            val sec = (remaining % 60000) / 1000
                            Text("Recording... ${min}:${"%02d".format(sec)}", color = Color.Red)
                        } else {
                            Text("Recording...", color = Color.Red)
                        }
                    } else {
                        Text("Dashboard")
                    }
                },
                actions = {
                    if (isSessionActive) {
                        Button(
                            onClick = {
                                viewModel.stopSession()
                                scope.launch { snackbarHostState.showSnackbar("Recording stopped") }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Stop Recording")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (!viewModel.hasStoragePermission) {
                                    context.startActivity(viewModel.getStoragePermissionIntent())
                                    scope.launch { snackbarHostState.showSnackbar("Grant storage permission, then try again") }
                                } else {
                                    val deviceCount = viewModel.connectedDevices.value.size
                                    val success = viewModel.startSession()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (success) "Recording started ($deviceCount devices)"
                                            else "Failed: $deviceCount connected devices, check storage permission"
                                        )
                                    }
                                }
                            }
                        ) {
                            Text("Start Recording")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(
                            onClick = {
                                if (!viewModel.hasStoragePermission) {
                                    context.startActivity(viewModel.getStoragePermissionIntent())
                                    scope.launch { snackbarHostState.showSnackbar("Grant storage permission, then try again") }
                                } else {
                                    val deviceCount = viewModel.connectedDevices.value.size
                                    val success = viewModel.startTimedSession()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (success) "Recording 2 min ($deviceCount devices)"
                                            else "Failed: $deviceCount connected devices, check storage permission"
                                        )
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text("Record 2 min")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (connectedDevices.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No devices connected", color = Color.Gray)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(connectedDevices, key = { it.address }) { device ->
                val status = deviceStatuses[device.address]
                when (device.type) {
                    DeviceType.SENSING -> {
                        val metrics = sensingMetrics[device.address] ?: SensingDeviceMetrics()
                        SensingDeviceCard(
                            device, status, metrics, viewModel,
                            imuSamples = imuHistory[device.address] ?: emptyList(),
                            tactileMatrix = liveTactileMatrix[device.address]
                        )
                    }
                    DeviceType.FEEDBACK -> {
                        val metrics = feedbackMetrics[device.address] ?: FeedbackDeviceMetrics()
                        FeedbackDeviceCard(device, status, metrics, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun SensingDeviceCard(
    device: StickyDevice,
    status: DeviceConnectionStatus?,
    metrics: SensingDeviceMetrics,
    viewModel: CharacterizationViewModel,
    imuSamples: List<ImuSample>,
    tactileMatrix: FloatArray?
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(device.name, fontWeight = FontWeight.Bold)
                StatusChip(status)
                Spacer(modifier = Modifier.weight(1f))
                Surface(color = Color(0xFFFF6B00).copy(alpha = 0.15f), shape = MaterialTheme.shapes.small) {
                    Text("Sensing", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp, color = Color(0xFFFF6B00))
                }
            }
            Text(device.address, fontSize = 11.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(8.dp))

            // Metrics
            val mono = FontFamily.Monospace
            val pl = metrics.packetLoss
            val lat = metrics.latency

            Text("IMU: ${"%.1f".format(pl.imuHz)} Hz | Tactile: ${"%.1f".format(pl.tactileHz)} Hz",
                fontFamily = mono, fontSize = 12.sp)
            Text("Packets: ${pl.totalReceived} recv | ${pl.totalLost} lost (${"%.2f".format(pl.lossRate * 100)}%)",
                fontFamily = mono, fontSize = 12.sp)

            if (lat.sampleCount > 0) {
                Text("Min-offset: ${lat.minOffset} ms | Jitter: ${lat.currentJitter} ms",
                    fontFamily = mono, fontSize = 12.sp)
            }
            if (lat.lastSensingRttMs != null) {
                Text("Sensing RTT: ${lat.lastSensingRttMs} ms (one-way ~${lat.lastSensingOneWayMs} ms)",
                    fontFamily = mono, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // IMU rate selector
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("IMU:", fontSize = 12.sp)
                listOf(25, 50, 100).forEach { rate ->
                    FilterChip(
                        selected = metrics.imuRateHz == rate,
                        onClick = { viewModel.setImuRate(device.address, rate) },
                        label = { Text("$rate", fontSize = 11.sp) }
                    )
                }
            }

            // Tactile rate slider
            var tactileSlider by remember { mutableFloatStateOf(metrics.tactileRateHz.toFloat()) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tact: ${tactileSlider.roundToInt()} Hz", fontSize = 12.sp, modifier = Modifier.width(80.dp))
                Slider(
                    value = tactileSlider,
                    onValueChange = { tactileSlider = it },
                    onValueChangeFinished = { viewModel.setTactileRate(device.address, tactileSlider.roundToInt()) },
                    valueRange = 0f..30f, steps = 29,
                    modifier = Modifier.weight(1f)
                )
            }

            // RTT ping interval
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("RTT Ping:", fontSize = 12.sp)
                listOf(0 to "Off", 1 to "1s", 3 to "3s", 5 to "5s").forEach { (sec, label) ->
                    FilterChip(
                        selected = metrics.rttPingIntervalSec == sec,
                        onClick = { viewModel.setRttPingInterval(device.address, sec) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }

            // Live visualization (collapsed by default)
            var showVisualization by remember { mutableStateOf(false) }
            TextButton(
                onClick = { showVisualization = !showVisualization },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (showVisualization) "Hide Visualization ▲" else "Show Visualization ▼")
            }
            if (showVisualization) {
                SensingVisualization(imuSamples, tactileMatrix)
            }
        }
    }
}

@Composable
private fun SensingVisualization(imuSamples: List<ImuSample>, tactileMatrix: FloatArray?) {
    Column {
        // Accelerometer
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Accel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            ChartLegendItem("X", ChartColorX)
            Spacer(modifier = Modifier.width(8.dp))
            ChartLegendItem("Y", ChartColorY)
            Spacer(modifier = Modifier.width(8.dp))
            ChartLegendItem("Z", ChartColorZ)
        }
        Spacer(modifier = Modifier.height(4.dp))
        ImuLineChart(
            samples = imuSamples,
            channel = ImuChannel.ACCEL,
            modifier = Modifier.fillMaxWidth().height(80.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Gyroscope
        Text("Gyro", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        ImuLineChart(
            samples = imuSamples,
            channel = ImuChannel.GYRO,
            modifier = Modifier.fillMaxWidth().height(80.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tactile patch
        Text("Tactile", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        if (tactileMatrix != null) {
            TactileHeatmap(
                matrix = tactileMatrix,
                modifier = Modifier.fillMaxWidth(0.5f)
            )
        } else {
            Text("No tactile data yet", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun ChartLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.sp)
    }
}

@Composable
private fun FeedbackDeviceCard(
    device: StickyDevice,
    status: DeviceConnectionStatus?,
    metrics: FeedbackDeviceMetrics,
    viewModel: CharacterizationViewModel
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(device.name, fontWeight = FontWeight.Bold)
                StatusChip(status)
                Spacer(modifier = Modifier.weight(1f))
                Surface(color = Color(0xFF0066FF).copy(alpha = 0.15f), shape = MaterialTheme.shapes.small) {
                    Text("Feedback", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp, color = Color(0xFF0066FF))
                }
            }
            Text(device.address, fontSize = 11.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(8.dp))

            // RTT metrics
            if (metrics.lastWriteRttMs != null) {
                Text("Write RTT: ${metrics.lastWriteRttMs} ms (one-way ~${metrics.lastWriteOneWayMs} ms)",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
            if (metrics.lastEchoRttMs != null) {
                Text("Echo RTT: ${metrics.lastEchoRttMs} ms (one-way ~${metrics.lastEchoOneWayMs} ms)",
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // RTT ping interval
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("RTT Ping:", fontSize = 12.sp)
                listOf(0 to "Off", 1 to "1s", 3 to "3s", 5 to "5s").forEach { (sec, label) ->
                    FilterChip(
                        selected = metrics.rttPingIntervalSec == sec,
                        onClick = { viewModel.setRttPingInterval(device.address, sec) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Vibration controls
            var motorId by remember { mutableIntStateOf(0) }
            var durationMs by remember { mutableIntStateOf(100) }
            var intensity by remember { mutableIntStateOf(255) }
            var count by remember { mutableIntStateOf(1) }
            var gapMs by remember { mutableIntStateOf(100) }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Motor:", fontSize = 12.sp)
                listOf(0 to "A", 1 to "B", 0xFF to "All").forEach { (id, label) ->
                    FilterChip(
                        selected = motorId == id,
                        onClick = { motorId = id },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Dur: ${durationMs}ms", fontSize = 12.sp, modifier = Modifier.width(90.dp))
                Slider(
                    value = durationMs.toFloat(),
                    onValueChange = { durationMs = it.roundToInt() },
                    valueRange = 50f..1000f,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Int: $intensity", fontSize = 12.sp, modifier = Modifier.width(90.dp))
                Slider(
                    value = intensity.toFloat(),
                    onValueChange = { intensity = it.roundToInt() },
                    valueRange = 0f..255f,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Count: $count", fontSize = 12.sp, modifier = Modifier.width(90.dp))
                Slider(
                    value = count.toFloat(),
                    onValueChange = { count = it.roundToInt() },
                    valueRange = 1f..10f, steps = 8,
                    modifier = Modifier.weight(1f)
                )
            }

            if (count > 1) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Gap: ${gapMs}ms", fontSize = 12.sp, modifier = Modifier.width(90.dp))
                    Slider(
                        value = gapMs.toFloat(),
                        onValueChange = { gapMs = it.roundToInt() },
                        valueRange = 0f..500f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    viewModel.sendVibration(device.address, motorId, durationMs, count, gapMs, intensity)
                }) {
                    Text("Play")
                }
                OutlinedButton(onClick = {
                    viewModel.stopVibration(device.address, motorId)
                }) {
                    Text("Stop")
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: DeviceConnectionStatus?) {
    val (label, color) = when (status) {
        DeviceConnectionStatus.CONNECTED -> "Connected" to Color(0xFF4CAF50)
        DeviceConnectionStatus.CONNECTING -> "Connecting" to Color(0xFFFFC107)
        DeviceConnectionStatus.RECONNECTING -> "Reconnecting" to Color(0xFFFFC107)
        DeviceConnectionStatus.DISCONNECTED -> "Disconnected" to Color.Gray
        DeviceConnectionStatus.FAILED -> "Failed" to Color.Red
        null -> "Unknown" to Color.Gray
    }
    Surface(color = color.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small) {
        Text(label, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontSize = 10.sp, color = color)
    }
}
