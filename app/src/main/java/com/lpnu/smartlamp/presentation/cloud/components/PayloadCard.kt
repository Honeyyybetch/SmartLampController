package com.lpnu.smartlamp.presentation.cloud.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.theme.ConsoleBackground
import com.lpnu.smartlamp.presentation.theme.ConsoleGreen
import com.lpnu.smartlamp.presentation.theme.ConsoleTextStyle
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Останній JSON, що пішов у Firebase. */
@Composable
internal fun PayloadCard(json: String) {
    SectionCard("Останній пакет (JSON)") {
        Box(
            Modifier
                .fillMaxWidth()
                .background(ConsoleBackground, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Text(json.ifEmpty { "{ }  — ще нічого не відправлено" }, color = ConsoleGreen, style = ConsoleTextStyle)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PayloadCardPreview() = SmartLampTheme { PayloadCard("{\n  \"value\": 37.0,\n  \"systemState\": \"NORMAL\"\n}") }
