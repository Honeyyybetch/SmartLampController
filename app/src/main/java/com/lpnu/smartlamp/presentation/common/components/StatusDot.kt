package com.lpnu.smartlamp.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.presentation.theme.SafeGreen

/** Кольоровий індикатор стану (зелений / червоний / жовтий / сірий). */
@Composable
fun StatusDot(color: Color, size: Dp = 12.dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(color, CircleShape))
}

@Preview
@Composable
private fun StatusDotPreview() = StatusDot(SafeGreen, 18.dp)
