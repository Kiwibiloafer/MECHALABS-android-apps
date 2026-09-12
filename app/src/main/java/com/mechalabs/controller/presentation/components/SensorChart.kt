package com.mechalabs.controller.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.StarkWhite
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf

@Composable
fun SensorChart(
    dataPoints: List<Float>,
    modifier: Modifier = Modifier
) {
    val modelProducer = remember { ChartEntryModelProducer() }
    
    // Update data whenever dataPoints changes
    remember(dataPoints) {
        val entries = dataPoints.mapIndexed { index, value -> entryOf(index, value) }
        modelProducer.setEntries(entries)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .neoBrutalismShadow(offsetX = 4.dp, offsetY = 4.dp)
            .background(StarkWhite)
            .border(2.dp, AbsoluteBlack)
            .padding(16.dp)
    ) {
        if (dataPoints.isNotEmpty()) {
            Chart(
                chart = lineChart(),
                chartModelProducer = modelProducer,
                startAxis = rememberStartAxis(),
                bottomAxis = rememberBottomAxis(),
                modifier = Modifier.height(200.dp)
            )
        }
    }
}
