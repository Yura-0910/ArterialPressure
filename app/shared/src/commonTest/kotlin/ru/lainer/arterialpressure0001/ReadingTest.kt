package ru.lainer.arterialpressure0001

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ReadingTest {

    @Test
    fun parsesFullLine() {
        val result = assertIs<ParseResult.Success>(parseReadings("120,80,65,Правая,Утро"))
        val reading = result.readings.single()

        assertEquals(120, reading.systolic)
        assertEquals(80, reading.diastolic)
        assertEquals(65, reading.pulse)
        assertEquals("Правая", reading.arm)
        assertEquals("Утро", reading.note)
    }

    @Test
    fun keepsCommasInNote() {
        val result = assertIs<ParseResult.Success>(
            parseReadings("130,85,70,Левая,После прогулки, вечером")
        )

        assertEquals("После прогулки, вечером", result.readings.single().note)
    }

    @Test
    fun skipsBlankAndCommentLines() {
        val result = assertIs<ParseResult.Success>(
            parseReadings("\n# комментарий\n120,80,65\n")
        )
        val reading = result.readings.single()

        assertEquals("—", reading.arm)
        assertEquals("", reading.note)
    }

    @Test
    fun reportsInvalidLineNumber() {
        val result = assertIs<ParseResult.Failure>(parseReadings("120,80\n"))

        assertTrue(result.message.contains("Строка 1"), result.message)
    }

    @Test
    fun rejectsEmptyInput() {
        assertIs<ParseResult.Failure>(parseReadings("  \n# nothing"))
    }
}
