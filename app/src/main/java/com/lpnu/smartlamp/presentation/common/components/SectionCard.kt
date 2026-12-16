package com.lpnu.smartlamp.presentation.common.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Картка-секція з заголовком. accent — колір рамки (наприклад, червоний при тривозі). */
@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = accent?.let { BorderStroke(2.dp, it) },
        colors = CardDefaults.cardColors(
            containerColor = accent?.copy(alpha = 0.08f) ?: MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                trailing?.invoke()
            }
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionCardPreview() = SmartLampTheme {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionCard("Звичайна картка") { Text("Вміст") }
        SectionCard("Тривога", accent = AlarmRed) { Text("Критичний стан") }
    }
}
