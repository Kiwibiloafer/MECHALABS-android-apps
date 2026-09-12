package com.mechalabs.controller.presentation.screen.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import com.mechalabs.controller.presentation.components.NeoAlert
import com.mechalabs.controller.presentation.components.NeoButton
import com.mechalabs.controller.presentation.components.NeoDropdown
import com.mechalabs.controller.presentation.components.NeoDropdownDivider
import com.mechalabs.controller.presentation.components.NeoDropdownItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechalabs.controller.domain.model.ActuatorMode
import com.mechalabs.controller.domain.model.CustomStatusRule
import com.mechalabs.controller.presentation.components.NeoCard
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.CautionYellow
import com.mechalabs.controller.theme.RawConcrete
import com.mechalabs.controller.theme.StarkWhite

@Composable
fun ActuatorCard(
    state: SensorState,
    onToggle: (String, String?, Boolean) -> Unit,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val cardColor = if (state.isOn) CautionYellow else StarkWhite
    val statusText = if (state.isOn) "ON" else "OFF"

    NeoCard(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        containerColor = cardColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(
                name = state.name.ifEmpty { state.type.name },
                showMenu = showMenu,
                onMenuClick = { showMenu = true },
                onMenuDismiss = { showMenu = false },
                onEdit = { onEdit(state) },
                onDelete = { onDelete(state.id) }
            )

            // Status display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }

            // Toggle button
            NeoButton(
                onClick = { onToggle(state.id, state.controlCharacteristicUuid, !state.isOn) },
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (state.isOn) StarkWhite else RawConcrete
            ) {
                Text(statusText, color = AbsoluteBlack)
            }
        }
    }
}

@Composable
fun ReadOnlyActuatorCard(
    state: SensorState,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val cardColor = if (state.isOn) CautionYellow else StarkWhite
    val statusText = if (state.isOn) "ON" else "OFF"

    NeoCard(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        containerColor = cardColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(
                name = state.name.ifEmpty { state.type.name },
                showMenu = showMenu,
                onMenuClick = { showMenu = true },
                onMenuDismiss = { showMenu = false },
                onEdit = { onEdit(state) },
                onDelete = { onDelete(state.id) }
            )

            // Status display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }

            // Value display (read-only)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = state.value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }
        }
    }
}

@Composable
fun SliderCard(
    state: SensorState,
    onSliderChange: (String, String?, Int) -> Unit,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var sliderValue by remember(state.id) {
        mutableFloatStateOf(
            state.value.toFloatOrNull()?.coerceIn(state.minValue.toFloat(), state.maxValue.toFloat())
                ?: state.minValue.toFloat()
        )
    }
    var showInputDialog by remember { mutableStateOf(false) }
    var inputValue by remember(state.id) {
        mutableStateOf(
            state.value.toFloatOrNull()?.toInt()?.toString()
                ?: state.minValue.toString()
        )
    }

    LaunchedEffect(state.value) {
        state.value.toFloatOrNull()?.let {
            val clamped = it.coerceIn(state.minValue.toFloat(), state.maxValue.toFloat())
            sliderValue = clamped
            inputValue = clamped.toInt().toString()
        }
    }

    val displayValue = sliderValue.toInt()
    val cardColor = if (displayValue > 0) CautionYellow else StarkWhite

    NeoCard(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        containerColor = cardColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(
                name = state.name.ifEmpty { state.type.name },
                showMenu = showMenu,
                onMenuClick = { showMenu = true },
                onMenuDismiss = { showMenu = false },
                onEdit = { onEdit(state) },
                onDelete = { onDelete(state.id) }
            )

            // Value display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
                    .clickable {
                        inputValue = sliderValue.toInt().toString()
                        showInputDialog = true
                    }
            ) {
                Text(
                    text = "$displayValue",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }

            // Slider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Slider(
                        value = sliderValue,
                        onValueChange = { sliderValue = it },
                        onValueChangeFinished = {
                            onSliderChange(state.id, state.controlCharacteristicUuid, sliderValue.toInt())
                        },
                        valueRange = state.minValue.toFloat()..state.maxValue.toFloat(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Manual input dialog
    if (showInputDialog) {
        NeoAlert(
            onDismissRequest = { showInputDialog = false },
            title = { Text("Enter Value", fontWeight = FontWeight.SemiBold) },
            text = {
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = { inputValue = it },
                    label = { Text("Value (${state.minValue} - ${state.maxValue})") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                NeoButton(
                    onClick = {
                        val value = inputValue.toIntOrNull()
                        if (value != null && value in state.minValue..state.maxValue) {
                            sliderValue = value.toFloat()
                            onSliderChange(state.id, state.controlCharacteristicUuid, value)
                            showInputDialog = false
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                NeoButton(
                    onClick = { showInputDialog = false },
                    containerColor = StarkWhite
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SensorCard(
    state: SensorState,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    NeoCard(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(
                name = state.name.ifEmpty { state.type.name },
                showMenu = showMenu,
                onMenuClick = { showMenu = true },
                onMenuDismiss = { showMenu = false },
                onEdit = { onEdit(state) },
                onDelete = { onDelete(state.id) }
            )

            // "Data Readouts — Angka berukuran besar monospace dalam kotak bergaris hitam tegas, menyerupai segmen LCD."
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = "${state.value} ${state.type.unit}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }
        }
    }
}

@Composable
fun DetectionCard(
    state: SensorState,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    val raw = state.value.trim()
    val num = raw.toDoubleOrNull()
    val thresh = state.detectionThreshold.trim().toDoubleOrNull()
    val threshMax = state.detectionThresholdMax.trim().toDoubleOrNull()

    val isDetected = when (state.detectionOperator) {
        "=" -> {
            if (num != null && thresh != null) {
                num == thresh
            } else {
                raw.equals(state.detectionThreshold.trim(), ignoreCase = true) ||
                (state.detectionThreshold.trim() == "1" && (raw == "1" || raw.equals("true", ignoreCase = true) || raw.equals("detected", ignoreCase = true) || raw.equals("on", ignoreCase = true)))
            }
        }
        ">" -> if (num != null && thresh != null) num > thresh else false
        "<" -> if (num != null && thresh != null) num < thresh else false
        ">=" -> if (num != null && thresh != null) num >= thresh else false
        "<=" -> if (num != null && thresh != null) num <= thresh else false
        "RANGE" -> if (num != null && thresh != null && threshMax != null) num in thresh..threshMax else false
        else -> raw == "1" || raw.equals("true", ignoreCase = true) || raw.equals("detected", ignoreCase = true)
    }

    val cardColor = if (isDetected) CautionYellow else StarkWhite
    val statusText = if (isDetected) "DETECTED" else "NOT DETECTED"

    NeoCard(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        containerColor = cardColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(
                name = state.name.ifEmpty { state.type.name },
                showMenu = showMenu,
                onMenuClick = { showMenu = true },
                onMenuDismiss = { showMenu = false },
                onEdit = { onEdit(state) },
                onDelete = { onDelete(state.id) }
            )

            // Status display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AbsoluteBlack
                )
            }

            // Value display (read-only raw value)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = state.value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }
        }
    }
}

@Composable
fun CustomSensorCard(
    state: SensorState,
    onToggle: (String, String?, Boolean) -> Unit,
    onSliderChange: (String, String?, Int) -> Unit,
    onEdit: (SensorState) -> Unit,
    onDelete: (String) -> Unit
) {
    if (state.isCustomActuator) {
        if (state.actuatorMode == ActuatorMode.SLIDER) {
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
        return
    }

    var showMenu by remember { mutableStateOf(false) }
    val rules = remember(state.customRulesJson) {
        CustomStatusRule.jsonToList(state.customRulesJson)
    }

    val matchedRule = rules.firstOrNull { it.matches(state.value) }
    val statusText = matchedRule?.label ?: if (rules.isNotEmpty()) "NORMAL" else null
    val isAlert = statusText != null &&
            !statusText.equals("SAFE", ignoreCase = true) &&
            !statusText.equals("NORMAL", ignoreCase = true) &&
            !statusText.equals("OK", ignoreCase = true)
    val cardColor = if (isAlert) CautionYellow else StarkWhite

    val unitString = if (state.customUnit.isNotBlank()) " ${state.customUnit}" else ""
    val displayText = "${state.value}$unitString"

    NeoCard(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        containerColor = cardColor
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(
                name = state.name.ifEmpty { state.type.name },
                showMenu = showMenu,
                onMenuClick = { showMenu = true },
                onMenuDismiss = { showMenu = false },
                onEdit = { onEdit(state) },
                onDelete = { onDelete(state.id) }
            )

            // If custom status rules exist, display status box
            if (statusText != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StarkWhite)
                        .border(2.dp, AbsoluteBlack)
                        .padding(8.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AbsoluteBlack
                    )
                }
            }

            // Value display (with custom unit)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarkWhite)
                    .border(2.dp, AbsoluteBlack)
                    .padding(8.dp)
            ) {
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = AbsoluteBlack
                )
            }
        }
    }
}

@Composable
fun CardHeader(
    name: String,
    showMenu: Boolean,
    onMenuClick: () -> Unit,
    onMenuDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 14.sp
            ),
            color = AbsoluteBlack,
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier.width(32.dp).height(32.dp)
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Menu",
                    tint = CautionYellow,
                    modifier = Modifier.width(20.dp).height(20.dp)
                )
            }

            NeoDropdown(
                expanded = showMenu,
                onDismissRequest = onMenuDismiss
            ) {
                NeoDropdownItem(
                    onClick = {
                        onMenuDismiss()
                        onEdit()
                    }
                ) {
                    Text("Setting")
                }
                NeoDropdownDivider()
                NeoDropdownItem(
                    onClick = {
                        onMenuDismiss()
                        onDelete()
                    }
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
