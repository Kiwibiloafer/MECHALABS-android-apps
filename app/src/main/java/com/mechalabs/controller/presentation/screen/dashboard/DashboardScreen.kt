package com.mechalabs.controller.presentation.screen.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.mechalabs.controller.domain.model.SensorType
import com.mechalabs.controller.presentation.components.NeoButton
import com.mechalabs.controller.theme.MechalabsTheme

data class SensorState(
    val id: String,
    val type: SensorType,
    val name: String,
    val value: String,
    val serviceUuid: String = "", // Service UUID for the characteristic
    val controlCharacteristicUuid: String? = null, // Optional UUID for toggle/control
    val isOn: Boolean = false, // Current state for actuators
    val actuatorMode: com.mechalabs.controller.domain.model.ActuatorMode = com.mechalabs.controller.domain.model.ActuatorMode.TOGGLE,
    val minValue: Int = 0,
    val maxValue: Int = 100,
    val customUnit: String = "",
    val isCustomActuator: Boolean = false,
    val detectionOperator: String = "=",
    val detectionThreshold: String = "1",
    val detectionThresholdMax: String = "100",
    val customRulesJson: String = ""
)

@Composable
fun DashboardScreen(
    deviceName: String,
    sensorStates: List<SensorState>,
    onAddWidget: () -> Unit,
    onBack: () -> Unit,
    onToggle: (String, String?, Boolean) -> Unit = { _, _, _ -> }, // Callback for toggle: (sensorId, controlCharUuid, newState)
    onSliderChange: (String, String?, Int) -> Unit = { _, _, _ -> }, // Callback for slider: (sensorId, controlCharUuid, value)
    onEdit: (SensorState) -> Unit = {}, // Callback for edit: (sensorState)
    onDelete: (String) -> Unit = {}, // Callback for delete: (sensorId)
    errorMessage: String? = null,
    clearError: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(it)
                clearError()
            }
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
            text = deviceName.uppercase(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(sensorStates, key = { it.id }) { state ->
                DashboardSensorCard(
                    state = state,
                    onToggle = onToggle,
                    onSliderChange = onSliderChange,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NeoButton(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Text("BACK")
            }
            NeoButton(
                onClick = onAddWidget,
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Text("ADD")
            }

        }

        SnackbarHost(hostState = snackbarHostState)
    }
}

@Composable
fun DashboardSensorCard(
    state: SensorState,
    onToggle: (String, String?, Boolean) -> Unit,
    onSliderChange: (String, String?, Int) -> Unit,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    when {
        state.type == SensorType.DETECTION -> {
            DetectionCard(
                state = state,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
        state.type == SensorType.CUSTOM -> {
            CustomSensorCard(
                state = state,
                onToggle = onToggle,
                onSliderChange = onSliderChange,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
        state.type.isActuator -> {
            if (state.controlCharacteristicUuid != null) {
                // Has control characteristic - show interactive card
                if (state.actuatorMode == com.mechalabs.controller.domain.model.ActuatorMode.SLIDER) {
                    SliderCard(
                        state = state,
                        onSliderChange = onSliderChange,
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                } else {
                    ActuatorCard(
                        state = state,
                        onToggle = onToggle,
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                }
            } else {
                // No control characteristic - show read-only status card
                ReadOnlyActuatorCard(
                    state = state,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
        }
        else -> {
            // Standard sensor card (read-only)
            SensorCard(
                state = state,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun DashboardScreenPreview() {
    MechalabsTheme {
        val mockStates = listOf(
            SensorState("1", SensorType.TEMPERATURE, "Temp", "28.5", serviceUuid = "0000181A-0000-1000-8000-00805F9B34FB"),
            SensorState("2", SensorType.HUMIDITY, "Hum", "65", serviceUuid = "0000181A-0000-1000-8000-00805F9B34FB")
        )
        DashboardScreen(
            deviceName = "ESP32_LIVING_ROOM",
            sensorStates = mockStates,
            onAddWidget = {},
            onBack = {},
            onToggle = { _, _, _ -> },
            onEdit = {},
            onDelete = {}
        )
    }
}
