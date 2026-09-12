package com.mechalabs.controller.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.mechalabs.controller.theme.AbsoluteBlack
import com.mechalabs.controller.theme.CautionYellow
import com.mechalabs.controller.theme.StarkWhite

/**
 * A custom modifier to add a Neo-Brutalism solid hard shadow.
 */
fun Modifier.neoBrutalismShadow(
    shadowColor: Color = AbsoluteBlack,
    offsetX: Dp = 4.dp,
    offsetY: Dp = 4.dp,
    borderWidth: Dp = 2.dp
) = this.drawBehind {
    drawRect(
        color = shadowColor,
        topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
        size = size
    )
}

@Composable
fun NeoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = CautionYellow,
    contentColor: Color = AbsoluteBlack,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = androidx.compose.ui.platform.LocalView.current

    androidx.compose.runtime.LaunchedEffect(isPressed) {
        if (isPressed) {
            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
            view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_PRESS)
        }
    }

    // When pressed, the button translates down and right
    val xOffset by animateDpAsState(targetValue = if (isPressed) 2.dp else 0.dp, label = "xOffset")
    val yOffset by animateDpAsState(targetValue = if (isPressed) 2.dp else 0.dp, label = "yOffset")
    
    // The shadow shrinks when pressed to give the illusion of pushing down
    val shadowOffsetX by animateDpAsState(targetValue = if (isPressed) 2.dp else 4.dp, label = "shadowX")
    val shadowOffsetY by animateDpAsState(targetValue = if (isPressed) 2.dp else 4.dp, label = "shadowY")

    Box(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp) // Make room for the shadow
    ) {
        // Shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffsetX, y = shadowOffsetY)
                .background(AbsoluteBlack)
        )
        
        // Button layer
        Button(
            onClick = onClick,
            interactionSource = interactionSource,
            enabled = enabled,
            shape = RoundedCornerShape(0.dp),
            border = BorderStroke(2.dp, AbsoluteBlack),
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor,
                disabledContainerColor = Color.LightGray,
                disabledContentColor = Color.DarkGray
            ),
            modifier = Modifier.offset(x = xOffset, y = yOffset)
        ) {
            ProvideTextStyle(value = MaterialTheme.typography.labelMedium) {
                content()
            }
        }
    }
}

@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = StarkWhite,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .padding(end = 4.dp, bottom = 4.dp)
            .neoBrutalismShadow()
    ) {
        Surface(
            modifier = Modifier.border(2.dp, AbsoluteBlack),
            shape = RoundedCornerShape(0.dp),
            color = containerColor
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun NeoAlert(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp, bottom = 4.dp)
                    .neoBrutalismShadow()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, AbsoluteBlack),
                    shape = RoundedCornerShape(0.dp),
                    color = StarkWhite
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProvideTextStyle(value = MaterialTheme.typography.headlineSmall) {
                                title()
                            }
                        }

                        // Content
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProvideTextStyle(value = MaterialTheme.typography.bodyMedium) {
                                text()
                            }
                        }

                        // Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dismissButton()
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeoDropdown(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CautionYellow,
    offsetY: Dp = 32.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    if (expanded) {
        val density = LocalDensity.current
        val yPx = remember(density, offsetY) { with(density) { offsetY.roundToPx() } }

        Popup(
            alignment = Alignment.TopEnd,
            offset = IntOffset(0, yPx),
            onDismissRequest = onDismissRequest
        ) {
            Box(
                modifier = modifier
                    .width(60.dp)
                    .padding(end = 2.dp, bottom = 2.dp)
                    .neoBrutalismShadow(offsetX = 2.dp, offsetY = 2.dp)
            ) {
                Surface(
                    modifier = Modifier.border(2.dp, AbsoluteBlack),
                    shape = RoundedCornerShape(0.dp),
                    color = containerColor
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun NeoDropdownItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(vertical = 4.dp, horizontal = 4.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        ProvideTextStyle(
            value = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = AbsoluteBlack
            )
        ) {
            content()
        }
    }
}

@Composable
fun NeoDropdownDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.5.dp,
    color: Color = AbsoluteBlack
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = color
    )
}
