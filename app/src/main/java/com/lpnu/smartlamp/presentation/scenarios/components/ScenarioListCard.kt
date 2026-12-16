package com.lpnu.smartlamp.presentation.scenarios.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.domain.model.SmartScenario
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.scenarios.ScenariosIntent
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

@Composable
internal fun ScenarioListCard(scenarios: List<SmartScenario>, onIntent: (ScenariosIntent) -> Unit) {
    SectionCard("Мої сценарії (${scenarios.size}/${SmartScenario.MAX_SCENARIOS})") {
        if (scenarios.isEmpty()) Text("Сценаріїв ще немає", style = MaterialTheme.typography.bodySmall)
        scenarios.forEach { s ->
            ScenarioItem(
                s,
                onToggle = { onIntent(ScenariosIntent.ToggleScenario(s.id)) },
                onDelete = { onIntent(ScenariosIntent.DeleteScenario(s.id)) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScenarioListCardPreview() = SmartLampTheme { ScenarioListCard(PreviewData.scenarios) {} }
