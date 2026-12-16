package com.lpnu.smartlamp.presentation.scenarios.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lpnu.smartlamp.domain.model.ScenarioMetric
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Вибір одного варіанта з кількох (кнопки по [perRow] в рядку). Ввести «будь-що» неможливо. */
@Composable
internal fun <T> OptionSelector(
    label: String,
    options: List<T>,
    selected: T,
    title: (T) -> String,
    onSelect: (T) -> Unit,
    perRow: Int = 3,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        options.chunked(perRow).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { option ->
                    val text: @Composable () -> Unit = {
                        Text(title(option), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (option == selected) {
                        Button(onClick = { onSelect(option) }, modifier = Modifier.weight(1f)) { text() }
                    } else {
                        OutlinedButton(onClick = { onSelect(option) }, modifier = Modifier.weight(1f)) { text() }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionSelectorPreview() = SmartLampTheme {
    OptionSelector("Що вимірюємо", ScenarioMetric.entries, ScenarioMetric.TILT, { it.title }, {})
}
