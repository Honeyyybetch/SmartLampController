package com.lpnu.smartlamp.presentation.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.presentation.common.components.StatusDot
import com.lpnu.smartlamp.presentation.theme.SafeGreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Рядок статусу з'єднання: індикатор + назва + значення + необов'язкова кнопка. */
@Composable
internal fun StatusRow(title: String, value: String, color: Color, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StatusDot(color)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        action?.invoke()
    }
}

@Preview(showBackground = true)
@Composable
private fun StatusRowPreview() = SmartLampTheme { StatusRow("Хмара", "Синхронізовано", SafeGreen) }
