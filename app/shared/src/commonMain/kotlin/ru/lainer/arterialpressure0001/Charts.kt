package ru.lainer.arterialpressure0001

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.letsPlot.Figure
import org.jetbrains.letsPlot.compose.PlotPanel
import org.jetbrains.letsPlot.geom.geomHLine
import org.jetbrains.letsPlot.geom.geomLine
import org.jetbrains.letsPlot.geom.geomPoint
import org.jetbrains.letsPlot.ggsize
import org.jetbrains.letsPlot.label.ggtitle
import org.jetbrains.letsPlot.label.xlab
import org.jetbrains.letsPlot.label.ylab
import org.jetbrains.letsPlot.letsPlot
import org.jetbrains.letsPlot.scale.scaleXContinuous
import org.jetbrains.letsPlot.themes.themeMinimal2

/** Строит линейный график одного показателя по списку измерений. */
fun buildPressureFigure(
    readings: List<Reading>,
    valueOf: (Reading) -> Int,
    title: String,
    color: String,
    axisLabel: String,
    normUpperBound: Int,
): Figure {
    val data = mapOf<String, Any>(
        "measurement" to readings.indices.map { it + 1 },
        "value" to readings.map(valueOf),
    )

    return letsPlot(data) +
        geomHLine(
            yintercept = normUpperBound,
            color = "#9E9E9E",
            linetype = "dashed",
            size = 1.0,
        ) +
        geomLine(color = color, size = 1.6) { x = "measurement"; y = "value" } +
        geomPoint(color = color, size = 3.6) { x = "measurement"; y = "value" } +
        scaleXContinuous(breaks = readings.indices.map { it + 1 }) +
        ggtitle(title, subtitle = "Пунктир — верхняя граница нормы ($normUpperBound)") +
        xlab("Измерение №") +
        ylab(axisLabel) +
        themeMinimal2() +
        ggsize(900, 320)
}

/** Обёртка над Lets-Plot: рисует готовую фигуру внутри Compose. */
@Composable
fun PressurePlot(figure: Figure, modifier: Modifier = Modifier) {
    PlotPanel(
        figure = figure,
        modifier = modifier,
        computationMessagesHandler = { messages ->
            if (messages.isNotEmpty()) println(messages.joinToString("\n"))
        },
    )
}
