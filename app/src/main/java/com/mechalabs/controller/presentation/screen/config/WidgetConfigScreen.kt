package com.mechalabs.controller.presentation.screen.config

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mechalabs.controller.domain.model.ActuatorMode
import com.mechalabs.controller.domain.model.CustomStatusRule
import com.mechalabs.controller.domain.model.SensorType
import com.mechalabs.controller.presentation.components.NeoButton
import com.mechalabs.controller.presentation.viewmodel.WidgetConfigViewModel
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.CautionYellow
import com.mechalabs.controller.theme.StarkWhite
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetConfigScreen(
    deviceAddress: String,
    sensorId: String? = null,
    onBack: () -> Unit,
    viewModel: WidgetConfigViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var serviceUuid by remember { mutableStateOf("") }
    var charUuid by remember { mutableStateOf("") }
    var controlCharUuid by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(SensorType.TEMPERATURE) }
    var expanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var actuatorMode by remember { mutableStateOf(ActuatorMode.TOGGLE) }
    var minValue by remember { mutableStateOf("0") }
    var maxValue by remember { mutableStateOf("100") }
    var modeExpanded by remember { mutableStateOf(false) }

    // Detection specific states
    var detectionOperator by remember { mutableStateOf("=") }
    var detectionOperatorExpanded by remember { mutableStateOf(false) }
    var detectionThreshold by remember { mutableStateOf("1") }
    var detectionThresholdMax by remember { mutableStateOf("100") }

    // Custom specific states
    var isCustomActuator by remember { mutableStateOf(false) }
    var customUnit by remember { mutableStateOf("") }
    var customRules by remember { mutableStateOf<List<CustomStatusRule>>(emptyList()) }

    val isEditMode = sensorId != null

    LaunchedEffect(sensorId) {
        if (sensorId != null) {
            viewModel.loadSensorConfig(deviceAddress, sensorId)?.let { config ->
                name = config.name
                serviceUuid = config.serviceUuid
                charUuid = config.characteristicUuid
                controlCharUuid = config.controlCharacteristicUuid ?: ""
                selectedType = config.type
                actuatorMode = config.actuatorMode
                minValue = config.minValue.toString()
                maxValue = config.maxValue.toString()
                customUnit = config.customUnit
                isCustomActuator = config.isCustomActuator
                detectionOperator = config.detectionOperator
                detectionThreshold = config.detectionThreshold
                detectionThresholdMax = config.detectionThresholdMax
                customRules = CustomStatusRule.jsonToList(config.customRulesJson)
            }
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (isEditMode) "EDIT WIDGET" else "ADD WIDGET",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Widget Name (e.g. Living Room Temp)") },
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedType.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sensor Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        SensorType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.name) },
                                onClick = {
                                    selectedType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = serviceUuid,
                    onValueChange = { serviceUuid = it },
                    label = { Text("Service UUID (e.g. 181A)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = charUuid,
                    onValueChange = { charUuid = it },
                    label = { Text("Characteristic UUID (e.g. 2A6E)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Configuration for standard Actuator (Relay Switch)
                if (selectedType.isActuator) {
                    OutlinedTextField(
                        value = controlCharUuid,
                        onValueChange = { controlCharUuid = it },
                        label = { Text("Control Characteristic UUID (Optional - for toggle)") },
                        placeholder = { Text("Leave empty if read-only") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Actuator mode selection
                    ExposedDropdownMenuBox(
                        expanded = modeExpanded,
                        onExpandedChange = { modeExpanded = !modeExpanded }
                    ) {
                        OutlinedTextField(
                            value = actuatorMode.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Actuator Mode") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = modeExpanded,
                            onDismissRequest = { modeExpanded = false }
                        ) {
                            ActuatorMode.values().forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(mode.name) },
                                    onClick = {
                                        actuatorMode = mode
                                        modeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Min/Max value inputs for slider mode
                    if (actuatorMode == ActuatorMode.SLIDER) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = minValue,
                                onValueChange = { minValue = it },
                                label = { Text("Min Value") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = maxValue,
                                onValueChange = { maxValue = it },
                                label = { Text("Max Value") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    }
                }

                // Configuration for DETECTION type
                if (selectedType == SensorType.DETECTION) {
                    Text(
                        text = "DETECTION TRIGGER CONDITION",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val operators = listOf("=", ">", "<", ">=", "<=", "RANGE")
                    ExposedDropdownMenuBox(
                        expanded = detectionOperatorExpanded,
                        onExpandedChange = { detectionOperatorExpanded = !detectionOperatorExpanded }
                    ) {
                        OutlinedTextField(
                            value = when (detectionOperator) {
                                "=" -> "= (Exact match, e.g. 1)"
                                ">" -> "> (Greater than)"
                                "<" -> "< (Less than)"
                                ">=" -> ">= (Greater than or equal)"
                                "<=" -> "<= (Less than or equal)"
                                "RANGE" -> "RANGE (Between min and max)"
                                else -> detectionOperator
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Comparison Operator") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = detectionOperatorExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = detectionOperatorExpanded,
                            onDismissRequest = { detectionOperatorExpanded = false }
                        ) {
                            operators.forEach { op ->
                                val desc = when (op) {
                                    "=" -> "= (Exact match, e.g. 1)"
                                    ">" -> "> (Greater than)"
                                    "<" -> "< (Less than)"
                                    ">=" -> ">= (Greater than or equal)"
                                    "<=" -> "<= (Less than or equal)"
                                    "RANGE" -> "RANGE (Between min and max)"
                                    else -> op
                                }
                                DropdownMenuItem(
                                    text = { Text(desc) },
                                    onClick = {
                                        detectionOperator = op
                                        detectionOperatorExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (detectionOperator == "RANGE") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = detectionThreshold,
                                onValueChange = { detectionThreshold = it },
                                label = { Text("Min Value") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            OutlinedTextField(
                                value = detectionThresholdMax,
                                onValueChange = { detectionThresholdMax = it },
                                label = { Text("Max Value") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = detectionThreshold,
                            onValueChange = { detectionThreshold = it },
                            label = { Text("Trigger Threshold Value (e.g. 1)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    Text(
                        text = "Card displays DETECTED when the incoming value meets the condition above, otherwise NOT DETECTED.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Configuration for CUSTOM type
                if (selectedType == SensorType.CUSTOM) {
                    Text(
                        text = "CUSTOM SENSOR CONFIGURATION",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Mode Selector: Read-Only Sensor vs Actuator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeoButton(
                            onClick = { isCustomActuator = false },
                            modifier = Modifier.weight(1f),
                            containerColor = if (!isCustomActuator) CautionYellow else StarkWhite
                        ) {
                            Text("READ-ONLY", color = AbsoluteBlack, fontWeight = FontWeight.Bold)
                        }
                        NeoButton(
                            onClick = { isCustomActuator = true },
                            modifier = Modifier.weight(1f),
                            containerColor = if (isCustomActuator) CautionYellow else StarkWhite
                        ) {
                            Text("ACTUATOR", color = AbsoluteBlack, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (isCustomActuator) {
                        OutlinedTextField(
                            value = controlCharUuid,
                            onValueChange = { controlCharUuid = it },
                            label = { Text("Control Characteristic UUID") },
                            placeholder = { Text("UUID to write commands") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        ExposedDropdownMenuBox(
                            expanded = modeExpanded,
                            onExpandedChange = { modeExpanded = !modeExpanded }
                        ) {
                            OutlinedTextField(
                                value = actuatorMode.name,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Actuator Mode") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = modeExpanded,
                                onDismissRequest = { modeExpanded = false }
                            ) {
                                ActuatorMode.values().forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode.name) },
                                        onClick = {
                                            actuatorMode = mode
                                            modeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        if (actuatorMode == ActuatorMode.SLIDER) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = minValue,
                                    onValueChange = { minValue = it },
                                    label = { Text("Min Value") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )
                                OutlinedTextField(
                                    value = maxValue,
                                    onValueChange = { maxValue = it },
                                    label = { Text("Max Value") },
                                    modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                )
                            }
                        }
                    } else {
                        // Read-Only Custom: Custom Unit + Multi-Tier Status Rules
                        OutlinedTextField(
                            value = customUnit,
                            onValueChange = { customUnit = it },
                            label = { Text("Unit / Satuan (e.g. ppm, cm, V, lux)") },
                            placeholder = { Text("Leave empty if none") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Status Rules (e.g. SAFE, WARNING, DANGER)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    customRules = customRules + CustomStatusRule(
                                        operator = "<=",
                                        threshold = "100",
                                        label = "SAFE"
                                    )
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Rule")
                            }
                        }

                        if (customRules.isEmpty()) {
                            Text(
                                text = "No status rules added. Click '+' to add rules (e.g. Safe, Warning, Danger). Without rules, it will display as a standard sensor card.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            customRules.forEachIndexed { index, rule ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(StarkWhite)
                                        .border(2.dp, AbsoluteBlack)
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Rule #${index + 1}",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            IconButton(
                                                onClick = {
                                                    customRules = customRules.toMutableList().also { it.removeAt(index) }
                                                }
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Rule")
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            var opExpanded by remember { mutableStateOf(false) }
                                            ExposedDropdownMenuBox(
                                                expanded = opExpanded,
                                                onExpandedChange = { opExpanded = !opExpanded },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                OutlinedTextField(
                                                    value = rule.operator,
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    label = { Text("Op") },
                                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = opExpanded) },
                                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                                )
                                                ExposedDropdownMenu(
                                                    expanded = opExpanded,
                                                    onDismissRequest = { opExpanded = false }
                                                ) {
                                                    listOf("=", ">", "<", ">=", "<=", "RANGE").forEach { op ->
                                                        DropdownMenuItem(
                                                            text = { Text(op) },
                                                            onClick = {
                                                                customRules = customRules.toMutableList().also {
                                                                    it[index] = rule.copy(operator = op)
                                                                }
                                                                opExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            if (rule.operator == "RANGE") {
                                                OutlinedTextField(
                                                    value = rule.threshold,
                                                    onValueChange = { newVal ->
                                                        customRules = customRules.toMutableList().also {
                                                            it[index] = rule.copy(threshold = newVal)
                                                        }
                                                    },
                                                    label = { Text("Min") },
                                                    modifier = Modifier.weight(1f),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                                )
                                                OutlinedTextField(
                                                    value = rule.thresholdMax,
                                                    onValueChange = { newVal ->
                                                        customRules = customRules.toMutableList().also {
                                                            it[index] = rule.copy(thresholdMax = newVal)
                                                        }
                                                    },
                                                    label = { Text("Max") },
                                                    modifier = Modifier.weight(1f),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                                )
                                            } else {
                                                OutlinedTextField(
                                                    value = rule.threshold,
                                                    onValueChange = { newVal ->
                                                        customRules = customRules.toMutableList().also {
                                                            it[index] = rule.copy(threshold = newVal)
                                                        }
                                                    },
                                                    label = { Text("Threshold") },
                                                    modifier = Modifier.weight(1f),
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                                )
                                            }
                                        }

                                        OutlinedTextField(
                                            value = rule.label,
                                            onValueChange = { newLabel ->
                                                customRules = customRules.toMutableList().also {
                                                    it[index] = rule.copy(label = newLabel)
                                                }
                                            },
                                            label = { Text("Status Label (e.g. SAFE, WARNING, DANGER)") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                error?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }

            // Buttons at the bottom
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NeoButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("CANCEL")
                }
                NeoButton(
                    onClick = {
                        try {
                            val parsedService = parseUuid(serviceUuid)
                            val parsedChar = parseUuid(charUuid)
                            val parsedControlChar = if (controlCharUuid.isNotBlank()) parseUuid(controlCharUuid) else null
                            val parsedMinValue = minValue.toIntOrNull() ?: 0
                            val parsedMaxValue = maxValue.toIntOrNull() ?: 100
                            val customRulesJson = CustomStatusRule.listToJson(customRules)

                            viewModel.saveWidget(
                                deviceAddress = deviceAddress,
                                name = name,
                                serviceUuid = parsedService,
                                charUuid = parsedChar,
                                type = selectedType,
                                controlCharacteristicUuid = parsedControlChar,
                                actuatorMode = actuatorMode,
                                minValue = parsedMinValue,
                                maxValue = parsedMaxValue,
                                customUnit = customUnit.trim(),
                                isCustomActuator = (selectedType == SensorType.CUSTOM && isCustomActuator) || selectedType.isActuator,
                                detectionOperator = detectionOperator,
                                detectionThreshold = detectionThreshold.trim(),
                                detectionThresholdMax = detectionThresholdMax.trim(),
                                customRulesJson = customRulesJson
                            )
                            onBack()
                        } catch (e: Exception) {
                            error = "Invalid format: ${e.message}"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("SAVE")
                }
            }
        }
    }
}

private fun parseUuid(input: String): String {
    val clean = input.trim()
    return if (clean.length == 4) {
        "0000$clean-0000-1000-8000-00805f9b34fb"
    } else {
        UUID.fromString(clean).toString()
    }
}
