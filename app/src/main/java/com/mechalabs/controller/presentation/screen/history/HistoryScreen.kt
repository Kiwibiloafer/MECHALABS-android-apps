package com.mechalabs.controller.presentation.screen.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mechalabs.controller.domain.model.SensorData
import com.mechalabs.controller.presentation.components.NeoButton
import com.mechalabs.controller.presentation.components.neoBrutalismShadow
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.CautionYellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    historyData: List<SensorData>,
    onExportCsvClick: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("DATA HISTORY", style = MaterialTheme.typography.headlineMedium) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CautionYellow,
                        titleContentColor = AbsoluteBlack
                    )
                )
                androidx.compose.material3.HorizontalDivider(thickness = 2.dp, color = AbsoluteBlack)
            }
        },
        bottomBar = {
            Column {
                androidx.compose.material3.HorizontalDivider(thickness = 2.dp, color = AbsoluteBlack)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp)
                ) {
                    NeoButton(
                        onClick = onExportCsvClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("EXPORT TO CSV")
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = paddingValues,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (historyData.isEmpty()) {
                item {
                    Text(
                        text = "NO DATA LOGGED YET",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                items(historyData) { data ->
                    TimelineItem(data = data)
                }
            }
        }
    }
}

@Composable
fun TimelineItem(data: SensorData) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.getDefault())
    val dateString = dateFormat.format(Date(data.timestamp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Timeline line and dot
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .neoBrutalismShadow(offsetX = 2.dp, offsetY = 2.dp, borderWidth = 2.dp)
                    .background(CautionYellow)
                    .border(2.dp, AbsoluteBlack)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .background(AbsoluteBlack)
            )
        }

        // Data card
        Box(
            modifier = Modifier
                .weight(1f)
                .neoBrutalismShadow(offsetX = 4.dp, offsetY = 4.dp)
                .background(MaterialTheme.colorScheme.surface)
                .border(2.dp, AbsoluteBlack)
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = dateString,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Sensor: ${data.sensorId}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "Value: ${data.value}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
