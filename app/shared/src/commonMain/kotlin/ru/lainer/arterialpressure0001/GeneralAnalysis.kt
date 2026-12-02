package ru.lainer.arterialpressure0001

import org.oremif.kstats.descriptive.mean
import org.oremif.kstats.descriptive.mode
import org.oremif.kstats.descriptive.percentile
import org.oremif.kstats.descriptive.standardDeviation
import kotlin.collections.mutableListOf
import kotlin.math.roundToInt

fun generalAnalysis(readings: List<Reading>) : MutableList<String> {
    val upperPressure = mutableListOf<Double>() // Список значений верхнего давления
    val lowerPressure = mutableListOf<Double>() // Список значений нижнего давления

    for (reading in readings){
        upperPressure.add(reading.systolic.toDouble())
        lowerPressure.add(reading.diastolic.toDouble())
    }

    val result = mutableListOf<String>()

    result.add("----------------------------------")
    result.add("Верхнее давление (минимум):: ${upperPressure.min()}")
    result.add("Верхнее давление (максимум):: ${upperPressure.max()}")
    result.add("----------------------------------")
    result.add("Нижнее давление (Минимум):: ${lowerPressure.min()}")
    result.add("Нижнее давление (Максимум):: ${lowerPressure.max()}")
    result.add("----------------------------------")
    result.add("Среднее значение верхнего давления = ${upperPressure.mean()}")
    result.add("Среднее значение нижнего давления = ${lowerPressure.mean()}")
    result.add("----------------------------------")
    val stdDeviation = """
    Стандартное отклонение - это мера разброса данных относительно их среднего значения.
    """.trimIndent()
    result.add(stdDeviation)
    result.add("Стандартное отклонение для Верхнего давления:: ${upperPressure.standardDeviation()}")
    result.add("Стандартное отклонение для Нижнего давления:: ${lowerPressure.standardDeviation()}")
    result.add("----------------------------------")
    val modaText = """
    Мода - это значение, которое встречается в наборе данных чаще всего.
    """.trimIndent()
    result.add(modaText)
    val modesUpperPressure = upperPressure.mode()  // Возвращает Set (может быть несколько мод)
    val modesLowerPressure = lowerPressure.mode()
    result.add("Наиболее частое Верхнее давление (мода):: ${modesUpperPressure.joinToString(" и ")}")
    result.add("Наиболее частое Нижнее давление (мода):: ${modesLowerPressure.joinToString(" и ")}")
    result.add("----------------------------------")
    val modaTextRound = """
    Здесь тоже Мода, но на округленных значениях давления.
    Округлял в большую сторону.
    Например:: 122 до 125, 127 до 130.
    """.trimIndent()
    result.add(modaTextRound)
    val roundedUpperPressure = upperPressure.map { value ->
        ((value + 4).toInt() / 5) * 5
    }
    val roundedLowerPressure = lowerPressure.map { value ->
        ((value + 4).toInt() / 5) * 5
    }
    val modesRoundedUpperPressure = roundedUpperPressure.mode()
    val modesRoundedLowerPressure = roundedLowerPressure.mode()
    result.add("Наиболее частое Верхнее давление (округленная мода):: ${modesRoundedUpperPressure.joinToString(" и ")}")
    result.add("Наиболее частое Нижнее давление (окргуленная мода):: ${modesRoundedLowerPressure.joinToString(" и ")}")
    result.add("----------------------------------")
    var percentileValue : Double = 80.0
    val procentilUpper = upperPressure.percentile(percentileValue)
    val procentilLower = lowerPressure.percentile(percentileValue)
    result.add("$percentileValue% Верхнего давления  находяться ниже или равно $procentilUpper мм рт. ст.")
    result.add("$percentileValue% Нижнего давления  находяться ниже или равно $procentilLower мм рт. ст.")
    result.add("----------------------------------")
    dolya(120.0, upperPressure, "Верхнее", result)
    dolya(130.0, upperPressure, "Верхнее", result)
    dolya(140.0, upperPressure, "Верхнее", result)
    dolya(150.0, upperPressure, "Верхнее", result)
    dolya(70.0, lowerPressure, "Нижнее", result)
    dolya(80.0, lowerPressure, "Нижнее", result)
    dolya(90.0, lowerPressure, "Нижнее", result)
    result.add("----------------------------------")

    return result
}

//Тут считаем долю значений выше порога.
fun dolya(davlenie: Double, data: MutableList<Double>,
          slovo: String, result : MutableList<String>): Unit{
    //Делаем неизменяемую копию данных
    val dataRadOnly = data.toList()

    val kolichestvoVishe = dataRadOnly.count { it >=  davlenie}
    val procent: Double = (kolichestvoVishe.toDouble()/dataRadOnly.size) * 100
    val formatted = format(procent)
    result.add("$slovo давление было на уровне $davlenie или выше в $formatted% измерений")
}

//Самостоятельно оставляем только два символа после запятой
fun format(procent : Double): String {
    val rounded = (procent * 100).roundToInt()
    val formatted = "${rounded / 100}.${
        (rounded % 100).toString().padStart(2, '0')
    }"

    return formatted
}