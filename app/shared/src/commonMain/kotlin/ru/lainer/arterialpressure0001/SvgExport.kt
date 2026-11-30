package ru.lainer.arterialpressure0001



import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt

/** Скачивает файл в браузере (data-URL, без взаимодействия с сервером) */




private fun niceStep(raw: Double): Double {
    if (raw <= 0) return 1.0
    val pow = 10.0.pow(floor(log10(raw)))
    val frac = raw / pow
    return (when {
        frac <= 1 -> 1.0
        frac <= 2 -> 2.0
        frac <= 5 -> 5.0
        else -> 10.0
    }) * pow
}

private fun xmlEsc(s: String): String =
    s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

/** Строит SVG-график (линия с точками, сетка, подписи, линия нормы) */
fun buildLineChartSvg(
    title: String,
    xLabels: List<String>,
    values: List<Double>,
    color: String,
    axisLabel: String,
    normUpperBound: Int? = null,
): String {
    if (values.isEmpty()) return ""

    val w = 940; val h = 520
    val mLeft = 70; val mRight = 30; val mTop = 60; val mBottom = 100
    val plotW = w - mLeft - mRight
    val plotH = h - mTop - mBottom

    val yLo = normUpperBound?.let { minOf(values.min(), it.toDouble()) } ?: values.min()
    val yHi = normUpperBound?.let { maxOf(values.max(), it.toDouble()) } ?: values.max()
    val step = niceStep((yHi - yLo).takeIf { it > 0.0 } ?: 1.0)
    val yMin = floor(yLo / step) * step
    val yMax = ceil(yHi / step) * step

    fun xPos(i: Int): Double =
        if (values.size == 1) mLeft + plotW / 2.0
        else mLeft + plotW.toDouble() * i / (values.size - 1)
    fun yPos(v: Double): Double = mTop + plotH * (1.0 - (v - yMin) / (yMax - yMin))
    fun fmt(v: Double): String {
        val r = round(v * 10) / 10.0
        return if (abs(r - r.roundToInt()) < 1e-9) r.roundToInt().toString() else r.toString()
    }

    val sb = StringBuilder()
    sb.append("""<svg xmlns="http://www.w3.org/2000/svg" width="$w" height="$h" viewBox="0 0 $w $h">""")
    sb.append("""<rect x="0" y="0" width="$w" height="$h" fill="white"/>""")
    sb.append("""<text x="${w / 2}" y="34" text-anchor="middle" font-family="sans-serif" font-size="18" font-weight="bold" fill="#222222">""")
        .append(xmlEsc(title)).append("</text>")

    // сетка и подписи Y
    var yv = yMin
    while (yv <= yMax + step / 2) {
        val y = yPos(yv)
        sb.append("""<line x1="$mLeft" y1="$y" x2="${w - mRight}" y2="$y" stroke="#dddddd" stroke-width="1"/>""")
        sb.append("""<text x="${mLeft - 8}" y="$y" text-anchor="end" dominant-baseline="middle" font-family="sans-serif" font-size="12" fill="#444444">""")
            .append(fmt(yv)).append("</text>")
        yv += step
    }

    // оси
    sb.append("""<line x1="$mLeft" y1="$mTop" x2="$mLeft" y2="${mTop + plotH}" stroke="#333333" stroke-width="1.5"/>""")
    sb.append("""<line x1="$mLeft" y1="${mTop + plotH}" x2="${w - mRight}" y2="${mTop + plotH}" stroke="#333333" stroke-width="1.5"/>""")

    // подписи X (не чаще, чем примерно 12 штук)
    val labelStep = maxOf(1, ceil(values.size / 12.0).toInt())
    for (i in values.indices step labelStep) {
        val x = xPos(i)
        val ty = mTop + plotH + 22
        sb.append("""<line x1="$x" y1="${mTop + plotH}" x2="$x" y2="${mTop + plotH + 5}" stroke="#333333" stroke-width="1"/>""")
        sb.append("""<text x="$x" y="$ty" text-anchor="end" font-family="sans-serif" font-size="11" fill="#444444" transform="rotate(-35 $x $ty)">""")
            .append(xmlEsc(xLabels[i])).append("</text>")
    }

    // линия нормы
    if (normUpperBound != null) {
        val y = yPos(normUpperBound.toDouble())
        sb.append("""<line x1="$mLeft" y1="$y" x2="${w - mRight}" y2="$y" stroke="#e07a7a" stroke-width="1.5" stroke-dasharray="7 4"/>""")
        sb.append("""<text x="${w - mRight - 6}" y="${y - 6}" text-anchor="end" font-family="sans-serif" font-size="12" fill="#e07a7a">Норма ≤ $normUpperBound</text>""")
    }

    // линия данных + точки
    val points = values.indices.joinToString(" ") { i -> "${xPos(i)},${yPos(values[i])}" }
    sb.append("""<polyline points="$points" fill="none" stroke="$color" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round"/>""")
    for (i in values.indices) {
        sb.append("""<circle cx="${xPos(i)}" cy="${yPos(values[i])}" r="3.5" fill="$color"/>""")
    }

    // подпись оси Y
    sb.append("""<text transform="translate(20 ${mTop + plotH / 2}) rotate(-90)" text-anchor="middle" font-family="sans-serif" font-size="13" fill="#333333">""")
        .append(xmlEsc(axisLabel)).append("</text>")

    sb.append("</svg>")
    return sb.toString()
}
