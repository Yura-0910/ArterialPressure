package ru.lainer.arterialpressure0001

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
    val patient: String,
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
    var selectedPatient by remember { mutableStateOf(patients.first()) }
    var input by remember { mutableStateOf(sampleReadings) }
    var chartSet by remember { mutableStateOf<ChartSet?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val buildCharts: () -> Unit = {
        when (val result = parseReadings(input)) {
            is ParseResult.Success -> {
                error = null
                val readings = result.readings
                chartSet = ChartSet(
                    patient = selectedPatient,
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
                        normUpperBound = 90,
                    ),
                    pulse = buildPressureFigure(
                        readings = readings,
                        dateOf = Reading::date,
                        valueOf = Reading::pulse,
                        title = "Пульс",
                        color = "#2E7D32",
                        axisLabel = "уд/мин",
                        normUpperBound = 90,
                    ),
                )
            }

            is ParseResult.Failure -> {
                error = result.message
                chartSet = null
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 1100.dp
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Header()

            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    InputCard(
                        selectedPatient = selectedPatient,
                        onPatientSelected = { selectedPatient = it },
                        input = input,
                        onInputChange = { input = it },
                        error = error,
                        onBuild = buildCharts,
                        modifier = Modifier.width(460.dp),
                    )
                    ChartsArea(chartSet = chartSet, modifier = Modifier.weight(1f))
                }
            } else {
                InputCard(
                    selectedPatient = selectedPatient,
                    onPatientSelected = { selectedPatient = it },
                    input = input,
                    onInputChange = { input = it },
                    error = error,
                    onBuild = buildCharts,
                )
                ChartsArea(chartSet = chartSet, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Дневник артериального давления",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Compose Multiplatform + Lets-Plot · Kotlin/Wasm",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun InputCard(
    selectedPatient: String,
    onPatientSelected: (String) -> Unit,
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
            Text(
                text = "Выберите пациента",
                style = MaterialTheme.typography.labelLarge,
            )
            PatientDropdown(
                selectedPatient = selectedPatient,
                onPatientSelected = onPatientSelected,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Измерения",
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = "Одна строка — одно измерение: верхнее, нижнее, пульс, рука, замечание.\n" +
                        "Пример: 120,80,65,Правая,Утро",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                placeholder = { Text("120,80,65,Правая,Замечание") },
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
private fun PatientDropdown(
    selectedPatient: String,
    onPatientSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = selectedPatient,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
            )
            Text("▾")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            patients.forEach { patient ->
                DropdownMenuItem(
                    text = { Text(patient) },
                    onClick = {
                        onPatientSelected(patient)
                        expanded = false
                    },
                )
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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Пациент: ${chartSet.patient}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Измерений: ${chartSet.readings.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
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
