package com.mechalabs.controller.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.CautionYellow
import com.mechalabs.controller.theme.RawConcrete

enum class ConnectionStatus {
    CONNECTED, DISCONNECTED, ERROR
}

@Composable
fun StatusIndicator(
    status: ConnectionStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, text) = when (status) {
        ConnectionStatus.CONNECTED -> Triple(CautionYellow, AbsoluteBlack, "")
        ConnectionStatus.DISCONNECTED -> Triple(RawConcrete, AbsoluteBlack, "X")
        ConnectionStatus.ERROR -> Triple(AbsoluteBlack, CautionYellow, "!")
    }

    Box(
        modifier = modifier
            .size(24.dp)
            .background(backgroundColor)
            .border(2.dp, AbsoluteBlack),
        contentAlignment = Alignment.Center
    ) {
        if (text.isNotEmpty()) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = textColor
            )
        }
    }
}
