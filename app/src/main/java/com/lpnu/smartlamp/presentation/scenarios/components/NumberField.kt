package com.lpnu.smartlamp.presentation.scenarios.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Поле для числа: цифрова клавіатура, одиниці вимірювання, текст помилки під полем. */
@Composable
internal fun NumberField(
    label: String,
    value: String,
    unit: String,
    error: String?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        suffix = { Text(unit) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
private fun NumberFieldPreview() = SmartLampTheme {
    NumberField("Поріг тривоги", "200", "°", "Від 10 до 170 °", onValueChange = {})
}
