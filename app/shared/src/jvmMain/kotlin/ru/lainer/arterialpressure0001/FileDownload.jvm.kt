package ru.lainer.arterialpressure0001

import java.io.File

actual fun downloadFile(fileName: String, mime: String, content: String) {
    val dir = File(System.getProperty("user.home"), "Downloads")
    dir.mkdirs()
    File(dir, fileName).writeText(content, Charsets.UTF_8)
}
