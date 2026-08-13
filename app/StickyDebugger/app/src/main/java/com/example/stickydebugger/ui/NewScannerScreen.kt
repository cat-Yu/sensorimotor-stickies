package com.example.stickydebugger.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.stickydebugger.data.DeviceType
import com.example.stickydebugger.data.StickyDevice
import com.example.stickydebugger.viewmodel.CharacterizationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewScannerScreen(
    navController: NavController,
    viewModel: CharacterizationViewModel
) {
    val availableDevices by viewModel.availableDevices.collectAsState()
    var selectedAddresses by remember { mutableStateOf(setOf<String>()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            if (permissions.values.all { it }) {
                viewModel.startScanning()
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("BLE Characterization") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Scan controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = {
                    val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
                    } else {
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                    permissionLauncher.launch(permissions)
                }) {
                    Text("Scan")
                }

                if (selectedAddresses.isNotEmpty()) {
                    Button(onClick = {
                        viewModel.stopScanning()
                        viewModel.connectDevices(selectedAddresses.toList())
                        navController.navigate("dashboard")
                    }) {
                        Text("Connect (${selectedAddresses.size})")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (availableDevices.isEmpty()) {
                Text("No devices found. Tap Scan to start.", color = Color.Gray)
            }

            // Device list with checkboxes
            LazyColumn {
                items(availableDevices, key = { it.address }) { device ->
                    DeviceRow(
                        device = device,
                        isSelected = device.address in selectedAddresses,
                        onToggle = {
                            selectedAddresses = if (device.address in selectedAddresses) {
                                selectedAddresses - device.address
                            } else {
                                selectedAddresses + device.address
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceRow(device: StickyDevice, isSelected: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = isSelected, onCheckedChange = { onToggle() })
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(device.name, fontSize = 16.sp)
                val (typeLabel, typeColor) = when (device.type) {
                    DeviceType.SENSING -> "Sensing" to Color(0xFFFF6B00)
                    DeviceType.FEEDBACK -> "Feedback" to Color(0xFF0066FF)
                }
                Surface(
                    color = typeColor.copy(alpha = 0.15f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(typeLabel, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 11.sp, color = typeColor)
                }
            }
            Text("${device.address}  RSSI: ${device.rssi ?: "?"}",
                fontSize = 12.sp, color = Color.Gray)
        }
    }
}
