package ru.lainer.arterialpressure0001

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.letsPlot.Figure

private data class ChartSet(
    val readings: List<Reading>,
    val systolic: Figure,
    val diastolic: Figure,
    val pulse: Figure,
)

// Своя цветовая схема: фон страницы — белый, карточки (InputCard, графики) — зелёные
private val AppLightColorScheme = lightColorScheme(
    background = Color.White,
    onBackground = Color.Black,
    // surfaceContainer* отвечают за фон Card в Material 3
    surface = Color(0xFFE8F5E9),
    onSurface = Color.Black,
    surfaceContainerLowest = Color(0xFFE8F5E9),
    surfaceContainerLow = Color(0xFFE8F5E9),
    surfaceContainer = Color(0xFFE8F5E9),
    surfaceContainerHigh = Color(0xFFE8F5E9),
    surfaceContainerHighest = Color(0xFFE8F5E9),
    onSurfaceVariant = Color(0xFF1B5E20), // тёмно-зелёный цвет подписей на зелёном фоне
    primary = Color(0xFF2E7D32),          // зелёная кнопка
    onPrimary = Color.White,
)

@Composable
fun App() {

    MaterialTheme(colorScheme = AppLightColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            PressureScreen()
        }
    }
}

@Composable
private fun PressureScreen() {
    var input by remember { mutableStateOf(sampleReadings) }
    var chartSet by remember { mutableStateOf<ChartSet?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val buildCharts: () -> Unit = {
        when (val result = parseReadings(input)) {
            is ParseResult.Success -> {
                error = null
                val readings = result.readings
                chartSet = ChartSet(
                    readings = readings,
                    systolic = buildPressureFigure(
                        readings = readings,
                        dateOf = Reading::date,
                        valueOf = Reading::systolic,
                        title = "Верхнее давление (систолическое)",
                        color = "#C62828",
                        axisLabel = "мм рт. ст.",
                        normUpperBound = 140,
                    ),
                    diastolic = buildPressureFigure(
                        readings = readings,
                        dateOf = Reading::date,
                        valueOf = Reading::diastolic,
                        title = "Нижнее давление (диастолическое)",
                        color = "#1565C0",
                        axisLabel = "мм рт. ст.",
                        normUpperBound = 85,
                    ),
                    pulse = buildPressureFigure(
                        readings = readings,
                        dateOf = Reading::date,
                        valueOf = Reading::pulse,
                        title = "Пульс",
                        color = "#2E7D32",
                        axisLabel = "уд/мин",
                        normUpperBound = 80,
                    ),
                )
            }

            is ParseResult.Failure -> {
                error = result.message
                chartSet = null
            }
        }
    }

    val scrollState = rememberScrollState()

    val currentSet = chartSet

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, // выравнивание детей по центру
    ) {
        Header()

        InputCard(
            input = input,
            onInputChange = { input = it },
            error = error,
            onBuild = buildCharts,
            modifier = Modifier
                .width(460.dp)
                .height(480.dp),
        )

        if (currentSet != null) {
            ChartsArea(chartSet = currentSet, modifier = Modifier.fillMaxWidth())
        }

        Text(
            text = "Введите измерения и нажмите «Построить графики»",
            textAlign = TextAlign.Center,
            maxLines = 1,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Дневник артериального давления",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun InputCard(
    input: String,
    onInputChange: (String) -> Unit,
    error: String?,
    onBuild: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Измерения",
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = "Одна строка — одно измерение: \n" +
                            "Дата+время,верхнее давлен.,нижнее давлен.,пульс,рука,замечание.\n" +
                            "Пример: 15.08.2010 15:00,120,80,70,Правая,Днем",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    softWrap = false   // автоматический перенос выключен
                )
            }

            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                placeholder = { Text("Вставьте сюда результаты измерения давления") },
            )

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = onBuild,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Построить графики")
            }
        }
    }
}

@Composable
private fun ChartsArea(chartSet: ChartSet, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Измерений: ${chartSet.readings.size}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ExportButtonsRow(chartSet)

        ChartCard("Верхнее давление (систолическое)", chartSet.systolic)
        ChartCard("Нижнее давление (диастолическое)", chartSet.diastolic)
        ChartCard("Пульс", chartSet.pulse)
    }
}

@Composable
private fun ExportButtonsRow(chartSet: ChartSet) {
    val readings = chartSet.readings
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = {
            downloadFile(
                "systolic.svg", "image/svg+xml",
                buildLineChartSvg(
                    title = "Верхнее давление (систолическое)",
                    xLabels = readings.map { it.date },
                    values = readings.map { it.systolic.toDouble() },
                    color = "#C62828",
                    axisLabel = "мм рт. ст.",
                    normUpperBound = 140,
                )
            )
        }) { Text("SVG: систолическое") }

        Button(onClick = {
            downloadFile(
                "diastolic.svg", "image/svg+xml",
                buildLineChartSvg(
                    title = "Нижнее давление (диастолическое)",
                    xLabels = readings.map { it.date},
                    values = readings.map { it.diastolic.toDouble() },
                    color = "#1565C0",
                    axisLabel = "мм рт. ст.",
                    normUpperBound = 85,
                )
            )
        }) { Text("SVG: диастолическое") }

        Button(onClick = {
            downloadFile(
                "pulse.svg", "image/svg+xml",
                buildLineChartSvg(
                    title = "Пульс",
                    xLabels = readings.map { it.date },
                    values = readings.map { it.pulse.toDouble() },
                    color = "#2E7D32",
                    axisLabel = "уд/мин",
                    normUpperBound = 80,
                )
            )
        }) { Text("SVG: пульс") }

        Button(onClick = {
            val csv = buildString {
                append("\uFEFF") // BOM, чтобы кириллица не поехала в OpenOffice
                appendLine("Дата;Верхнее;Нижнее;Пульс")
                readings.forEach {
                    appendLine("${it.date};${it.systolic};${it.diastolic};${it.pulse}")
                }
            }
            downloadFile("давление.csv", "text/csv", csv)
        }) { Text("CSV") }
    }
}

@Composable
private fun ChartCard(title: String, figure: Figure) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            PressurePlot(
                figure = figure,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
            )
        }
    }
}
