package com.lpnu.smartlamp.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.LogEntry
import com.lpnu.smartlamp.domain.model.LogSource
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.theme.AiPurple
import com.lpnu.smartlamp.presentation.theme.ConsoleBackground
import com.lpnu.smartlamp.presentation.theme.ConsoleGreen
import com.lpnu.smartlamp.presentation.theme.ConsoleRed
import com.lpnu.smartlamp.presentation.theme.ConsoleText
import com.lpnu.smartlamp.presentation.theme.ConsoleTextStyle
import com.lpnu.smartlamp.presentation.theme.InfoBlue
import com.lpnu.smartlamp.presentation.theme.LampAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Журнал подій системи у вигляді консолі (автопрокрутка до останнього рядка). */
@Composable
fun LogConsoleCard(title: String, entries: List<LogEntry>, onClear: (() -> Unit)? = null) {
    val scroll = rememberScrollState()
    val time = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    LaunchedEffect(scroll) { snapshotFlow { scroll.maxValue }.collect { scroll.scrollTo(it) } }

    val clearButton: (@Composable () -> Unit)? =
        if (onClear == null) null
        else ({ TextButton(onClick = onClear) { Text("Очистити") } })
    SectionCard(title, trailing = clearButton) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp, max = 280.dp)
                .background(ConsoleBackground, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Column(Modifier.verticalScroll(scroll)) {
                if (entries.isEmpty()) Text("> очікування…", color = ConsoleText, style = ConsoleTextStyle)
                entries.forEach { e ->
                    Text(
                        "${time.format(Date(e.timeMs))} ${e.source.name.padEnd(8)} ${e.text}",
                        color = colorOf(e),
                        style = ConsoleTextStyle,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
            }
        }
    }
}

private fun colorOf(e: LogEntry): Color = when {
    e.ok == true -> ConsoleGreen
    e.ok == false -> ConsoleRed
    e.source == LogSource.AI -> AiPurple
    e.source == LogSource.CLOUD -> InfoBlue
    e.source == LogSource.MANUAL || e.source == LogSource.SCENARIO -> LampAmber
    else -> ConsoleText
}

@Preview(showBackground = true)
@Composable
private fun LogConsoleCardPreview() = com.lpnu.smartlamp.presentation.theme.SmartLampTheme {
    LogConsoleCard("Журнал", PreviewData.log, onClear = {})
}