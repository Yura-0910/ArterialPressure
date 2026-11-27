package ru.lainer.arterialpressure0001

/** Одно измерение артериального давления. */
data class Reading(
    val date: String,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val arm: String,
    val note: String,
)

val patients = listOf("Мазуров А.Т", "Мазурова Л.М")

val sampleReadings = """
    #01.12.2009 09:00,120,80,65,Правая,Это пример данных
""".trimIndent()

sealed interface ParseResult {
    data class Success(val readings: List<Reading>) : ParseResult
    data class Failure(val message: String) : ParseResult
}

/**
 * Разбирает многострочный текст с измерениями.
 *
 * Формат строки: `дата+время,верхнее давление,нижнее давление,пульс,рука,замечание`.
 * Пустые строки и строки, начинающиеся с `#`, игнорируются.
 */
fun parseReadings(text: String): ParseResult {
    val readings = mutableListOf<Reading>()

    text.lineSequence().forEachIndexed { index, rawLine ->
        val lineNumber = index + 1
        val line = rawLine.trim()
        if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed

        val parts = line.split(",", limit = 6).map { it.trim() }
        if (parts.size < 4) {
            return ParseResult.Failure(
                "Строка $lineNumber: ожидается формат " +
                        "«Дата+время,верхнее,нижнее,пульс,рука,замечание»."
            )
        }

        val date = parts[0]
        val systolic = parts[1].toIntOrNull()
        val diastolic = parts[2].toIntOrNull()
        val pulse = parts[3].toIntOrNull()
        if (date == null || systolic == null || diastolic == null || pulse == null) {
            return ParseResult.Failure(
                "Строка $lineNumber: сначало строка, затем три значения должны быть целыми числами"
            )
        }
        if (systolic !in 50..290) {
            return ParseResult.Failure("Строка $lineNumber: верхнее давление вне диапазона 50–290.")
        }
        if (diastolic !in 30..290) {
            return ParseResult.Failure("Строка $lineNumber: нижнее давление вне диапазона 30–290.")
        }
        if (pulse !in 30..300) {
            return ParseResult.Failure("Строка $lineNumber: пульс вне диапазона 30–300.")
        }

        readings += Reading(
            date = date,
            systolic = systolic,
            diastolic = diastolic,
            pulse = pulse,
            arm = parts.getOrNull(4).orEmpty().ifBlank { "—" },
            note = parts.getOrNull(5).orEmpty(),
        )
    }

    return if (readings.isEmpty()) {
        ParseResult.Failure("Добавьте хотя бы одну строку с измерением.")
    } else {
        ParseResult.Success(readings)
    }
}
