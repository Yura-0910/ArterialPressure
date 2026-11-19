package ru.lainer.arterialpressure0001

/** Одно измерение артериального давления. */
data class Reading(
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val arm: String,
    val note: String,
)

val patients = listOf("Мазуров А.Т", "Мазурова Л.М")

val sampleReadings = """
    120,80,65,Правая,Утро
    128,84,70,Левая,После завтрака
    135,88,76,Правая,После прогулки
    124,79,68,Правая,Перед обедом
    118,76,62,Левая,Вечер
    130,85,72,Правая,После ужина
""".trimIndent()

sealed interface ParseResult {
    data class Success(val readings: List<Reading>) : ParseResult
    data class Failure(val message: String) : ParseResult
}

/**
 * Разбирает многострочный текст с измерениями.
 *
 * Формат строки: `верхнее,нижнее,пульс,рука,замечание`.
 * Пустые строки и строки, начинающиеся с `#`, игнорируются.
 */
fun parseReadings(text: String): ParseResult {
    val readings = mutableListOf<Reading>()

    text.lineSequence().forEachIndexed { index, rawLine ->
        val lineNumber = index + 1
        val line = rawLine.trim()
        if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed

        val parts = line.split(",", limit = 5).map { it.trim() }
        if (parts.size < 3) {
            return ParseResult.Failure(
                "Строка $lineNumber: ожидается формат «верхнее,нижнее,пульс,рука,замечание»."
            )
        }

        val systolic = parts[0].toIntOrNull()
        val diastolic = parts[1].toIntOrNull()
        val pulse = parts[2].toIntOrNull()
        if (systolic == null || diastolic == null || pulse == null) {
            return ParseResult.Failure(
                "Строка $lineNumber: первые три значения должны быть целыми числами."
            )
        }
        if (systolic !in 60..260) {
            return ParseResult.Failure("Строка $lineNumber: верхнее давление вне диапазона 60–260.")
        }
        if (diastolic !in 30..160) {
            return ParseResult.Failure("Строка $lineNumber: нижнее давление вне диапазона 30–160.")
        }
        if (pulse !in 30..220) {
            return ParseResult.Failure("Строка $lineNumber: пульс вне диапазона 30–220.")
        }

        readings += Reading(
            systolic = systolic,
            diastolic = diastolic,
            pulse = pulse,
            arm = parts.getOrNull(3).orEmpty().ifBlank { "—" },
            note = parts.getOrNull(4).orEmpty(),
        )
    }

    return if (readings.isEmpty()) {
        ParseResult.Failure("Добавьте хотя бы одну строку с измерением.")
    } else {
        ParseResult.Success(readings)
    }
}
