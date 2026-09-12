package com.mechalabs.controller.presentation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechalabs.controller.domain.model.BleDevice
import com.mechalabs.controller.presentation.components.NeoButton
import com.mechalabs.controller.presentation.components.NeoCard
import androidx.compose.ui.graphics.Color
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.CautionYellow
import com.mechalabs.controller.theme.MechalabsTheme
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun HomeScreen(
    devices: List<BleDevice>,
    onScanClick: () -> Unit,
    onDeviceClick: (BleDevice) -> Unit
) {
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            "android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_CONNECT",
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        // If all requested permissions are granted or mostly granted
        val allGranted = results.values.all { it }
        val scanGranted = results["android.permission.BLUETOOTH_SCAN"] ?: false
        val fineLocGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        
        if (allGranted || scanGranted || fineLocGranted) {
            onScanClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .padding(top = 24.dp)
    ) {
        Text(
            text = "DEVICES",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (devices.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    // ── 404 Display ──────────────────────────────────────────
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-4).dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            text = "4",
                            style = MaterialTheme.typography.displayLarge.copy(
                                shadow = Shadow(
                                    color = CautionYellow,
                                    offset = Offset(6f, 6f),
                                    blurRadius = 0f
                                )
                            ),
                            color = AbsoluteBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.displayLarge.copy(
                                shadow = Shadow(
                                    color = CautionYellow,
                                    offset = Offset(6f, 6f),
                                    blurRadius = 0f
                                )
                            ),
                            color = CautionYellow,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.rotate(-12f)
                        )
                        Text(
                            text = "4",
                            style = MaterialTheme.typography.displayLarge.copy(
                                shadow = Shadow(
                                    color = CautionYellow,
                                    offset = Offset(6f, 6f),
                                    blurRadius = 0f
                                )
                            ),
                            color = AbsoluteBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // ── Neo-Brutalist Terminal Card ───────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 5.dp, bottom = 5.dp)
                            .drawBehind {
                                drawRect(
                                    color = AbsoluteBlack,
                                    topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                                    size = size
                                )
                            }
                            .border(2.dp, AbsoluteBlack)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Header row: dots + label + badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(10.dp).background(CautionYellow))
                                    Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.primaryContainer))
                                    Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.tertiaryContainer))
                                    Text(
                                        text = "DIAGNOSTIC_V2.0",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "MECHALABS_ERROR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Dark terminal screen
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.inverseSurface)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "( >_< ) // LOST",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                    Text(
                                        text = "◎",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CautionYellow
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "> STATUS: DEVICE_NOT_FOUND",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f),
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "> LATENCY: - MS (NO SIGNAL)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f),
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = "> SUGGESTION: PRESS SCAN BUTTON",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            // Spec grid: CODE / SECTOR
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "CODE:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "ERR_404_NULL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "SECTOR:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "BLE_SIGNAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(devices) { device ->
                    DeviceCard(device = device, onClick = { onDeviceClick(device) })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        NeoButton(
            onClick = { permissionLauncher.launch(permissions) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SCAN DEVICES")
        }
    }
}

@Composable
fun DeviceCard(device: BleDevice, onClick: () -> Unit) {
    NeoCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = device.name ?: "Unknown Device",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "MAC: ${device.address}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RSSI: ${device.rssi} dBm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
                
                NeoButton(
                    onClick = onClick,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("CONNECT")
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun HomeScreenPreview() {
    MechalabsTheme {
        val mockDevices = listOf(
            BleDevice("00:11:22:33:44:55", "ESP32_LIVING_ROOM", -55),
            BleDevice("66:77:88:99:AA:BB", "ESP32_GARAGE", -72)
        )
        HomeScreen(
            devices = mockDevices,
            onScanClick = {},
            onDeviceClick = {}
        )
    }
}
