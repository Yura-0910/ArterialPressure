package ru.lainer.arterialpressure0001

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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

@Composable
fun App() {

    MaterialTheme(colorScheme = lightColorScheme()) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, // выравнивание детей по центру
    ) {
        Header()

        // Карточка — по центру, фиксированной ширины
        InputCard(
            input = input,
            onInputChange = { input = it },
            error = error,
            onBuild = buildCharts,
            modifier = Modifier.width(460.dp),
        )

        // Графики — сразу под карточкой, на всю ширину
        ChartsArea(chartSet = chartSet, modifier = Modifier.fillMaxWidth())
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
            modifier = Modifier.padding(20.dp),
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
                    .height(240.dp),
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
private fun ChartsArea(chartSet: ChartSet?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (chartSet == null) {
            EmptyCharts()
        } else {
            Text(
                text = "Измерений: ${chartSet.readings.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ChartCard("Верхнее давление (систолическое)", chartSet.systolic)
            ChartCard("Нижнее давление (диастолическое)", chartSet.diastolic)
            ChartCard("Пульс", chartSet.pulse)
        }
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
                    .height(260.dp),
            )
        }
    }
}

@Composable
private fun EmptyCharts() {
    Card(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Введите измерения и нажмите «Построить графики»",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
