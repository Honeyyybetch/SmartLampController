package com.lpnu.smartlamp.presentation.cloud.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Підказка, якщо в local.properties немає адреси бази. */
@Composable
internal fun NotConfiguredCard() {
    SectionCard("Хмару ще не підключено", accent = LampAmber) {
        Text(
            "Додайте у local.properties рядок\nFIREBASE_DB_URL=https://<проєкт>-default-rtdb.<регіон>.firebasedatabase.app/\n" +
                "і перезберіть додаток. До того записи накопичуються в локальній БД.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotConfiguredCardPreview() = SmartLampTheme { NotConfiguredCard() }
