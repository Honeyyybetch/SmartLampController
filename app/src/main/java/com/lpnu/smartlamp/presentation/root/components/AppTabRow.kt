package com.lpnu.smartlamp.presentation.root.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lpnu.smartlamp.domain.model.SystemState
import com.lpnu.smartlamp.presentation.common.components.StatusDot
import com.lpnu.smartlamp.presentation.root.AppTab
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import com.lpnu.smartlamp.presentation.theme.WarningOrange

/** Вкладки. На «Головній» — кольорова крапка стану системи (видно з будь-якого екрана). */
@Composable
internal fun AppTabRow(selected: AppTab, systemState: SystemState, onSelect: (AppTab) -> Unit) {
    ScrollableTabRow(selectedTabIndex = selected.ordinal, modifier = Modifier.statusBarsPadding(), edgePadding = 8.dp) {
        AppTab.entries.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (tab == AppTab.DASHBOARD && systemState != SystemState.NORMAL) {
                            StatusDot(if (systemState == SystemState.CRITICAL) AlarmRed else WarningOrange, 8.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(tab.title, maxLines = 1)
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTabRowPreview() = SmartLampTheme { AppTabRow(AppTab.DASHBOARD, SystemState.CRITICAL) {} }
