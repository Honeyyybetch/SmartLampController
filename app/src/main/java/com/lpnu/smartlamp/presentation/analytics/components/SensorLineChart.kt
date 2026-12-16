package com.lpnu.smartlamp.presentation.analytics.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.lpnu.smartlamp.domain.model.SensorRecord
import com.lpnu.smartlamp.presentation.analytics.AnalyticsViewModel
import com.lpnu.smartlamp.presentation.common.components.SectionCard
import com.lpnu.smartlamp.presentation.preview.PreviewData
import com.lpnu.smartlamp.presentation.theme.AlarmRed
import com.lpnu.smartlamp.presentation.theme.LampAmber
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Лінійний графік MPAndroidChart: X — час, Y — нахил, °. Червоні точки — тривога. */
@Composable
internal fun SensorLineChart(records: List<SensorRecord>, thresholdDeg: Float) {
    val chartText = MaterialTheme.colorScheme.onSurface.toArgb()
    val chartLine = LampAmber.toArgb()
    val chartAlarm = AlarmRed.toArgb()
    val time = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    SectionCard("Нахил лампи, ° (останні ${AnalyticsViewModel.CHART_POINTS} записів)") {
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(280.dp),
            factory = { context ->
                LineChart(context).apply {
                    description.isEnabled = false
                    setNoDataText("Ще немає даних — покрутіть телефон")
                    setNoDataTextColor(chartText)
                    setTouchEnabled(true)
                    setPinchZoom(true)
                    axisRight.isEnabled = false
                    legend.textColor = chartText
                    xAxis.position = XAxis.XAxisPosition.BOTTOM
                    xAxis.textColor = chartText
                    xAxis.setLabelCount(4, false)
                    xAxis.setDrawGridLines(false)
                    axisLeft.textColor = chartText
                    axisLeft.axisMinimum = 0f
                    axisLeft.axisMaximum = 180f
                }
            },
            update = { chart ->
                chart.axisLeft.removeAllLimitLines()
                chart.axisLeft.addLimitLine(
                    LimitLine(thresholdDeg, "Поріг %.0f°".format(thresholdDeg)).apply {
                        lineColor = chartAlarm
                        lineWidth = 1.5f
                        textColor = chartAlarm
                        enableDashedLine(12f, 8f, 0f)
                    },
                )
                if (records.isEmpty()) {
                    chart.clear()
                    return@AndroidView
                }
                val base = records.first().timestamp
                val entries = records.map { Entry((it.timestamp - base) / 1000f, it.sensorValue) }
                val dataSet = LineDataSet(entries, "Нахил, °").apply {
                    color = chartLine
                    lineWidth = 2f
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                    setDrawValues(false)
                    setDrawCircles(true)
                    circleRadius = 2.5f
                    setDrawCircleHole(false)
                    setCircleColors(records.map { if (it.actionTriggered) chartAlarm else chartLine })
                    setDrawFilled(true)
                    fillColor = chartLine
                    fillAlpha = 40
                    highLightColor = AndroidColor.GRAY
                }
                chart.xAxis.valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String = time.format(Date(base + (value * 1000).toLong()))
                }
                chart.data = LineData(dataSet)
                chart.notifyDataSetChanged()
                chart.invalidate()
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SensorLineChartPreview() = SmartLampTheme { SensorLineChart(PreviewData.records, 45f) }
