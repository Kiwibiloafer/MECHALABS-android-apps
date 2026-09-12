package com.mechalabs.controller.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mechalabs.controller.presentation.components.NeoButton
import com.mechalabs.controller.presentation.components.neoBrutalismShadow
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.MechalabsTheme

@Composable
fun PinLockScreen(
    onPinSuccess: () -> Unit,
    correctPin: String = "1234" // Default for testing
) {
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    fun onNumberClick(number: Int) {
        if (enteredPin.length < 4) {
            enteredPin += number
            isError = false
            
            if (enteredPin.length == 4) {
                if (enteredPin == correctPin) {
                    onPinSuccess()
                } else {
                    isError = true
                    enteredPin = ""
                }
            }
        }
    }

    fun onBackspaceClick() {
        if (enteredPin.isNotEmpty()) {
            enteredPin = enteredPin.dropLast(1)
            isError = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "ENTER PIN",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = if (isError) "ACCESS DENIED" else "SYSTEM LOCKED",
            style = MaterialTheme.typography.labelMedium,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // PIN Indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .neoBrutalismShadow(offsetX = 2.dp, offsetY = 2.dp, borderWidth = 2.dp)
                        .background(if (index < enteredPin.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                        .border(2.dp, AbsoluteBlack)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(64.dp))
        
        // Keypad
        val keys = listOf(
            listOf(1, 2, 3),
            listOf(4, 5, 6),
            listOf(7, 8, 9),
            listOf(-1, 0, -2) // -1 is empty, -2 is backspace
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (row in keys) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    for (key in row) {
                        if (key == -1) {
                            Spacer(modifier = Modifier.size(72.dp))
                        } else if (key == -2) {
                            NeoButton(
                                onClick = { onBackspaceClick() },
                                modifier = Modifier.size(72.dp),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text("DEL", style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            NeoButton(
                                onClick = { onNumberClick(key) },
                                modifier = Modifier.size(72.dp),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = key.toString(),
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PinLockScreenPreview() {
    MechalabsTheme {
        PinLockScreen(onPinSuccess = {})
    }
}
