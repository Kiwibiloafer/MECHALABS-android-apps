package com.mechalabs.controller.screen.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mechalabs.controller.presentation.components.neoBrutalismShadow
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.MechalabsTheme
import kotlinx.coroutines.delay


@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit
) {
    LaunchedEffect(key1 = true) {
        delay(2000L) // 2 seconds delay
        onNavigateToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Neo-Brutalism style logo container
        Box(
            modifier = Modifier
                .neoBrutalismShadow(offsetX = 8.dp, offsetY = 8.dp)
                .background(MaterialTheme.colorScheme.primary)
                .border(2.dp, AbsoluteBlack)
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            Text(
                text = "MECHALABS",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    MechalabsTheme {
        SplashScreen(onNavigateToHome = {})
    }
}
