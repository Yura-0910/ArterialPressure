package ru.lainer.arterialpressure0001

import kotlinx.browser.document
import org.w3c.dom.HTMLAnchorElement

actual fun downloadFile(fileName: String, mime: String, content: String) {
    val link = document.createElement("a") as HTMLAnchorElement
    link.href = "data:$mime;charset=utf-8," + urlEncode(content)
    link.download = fileName
    document.body?.appendChild(link)
    link.click()
    link.remove()
}

private fun urlEncode(s: String): String = buildString {
    for (b in s.encodeToByteArray()) {
        val i = b.toInt()
        val c = i.toChar()
        if (i in 0x41..0x5A || i in 0x61..0x7A || i in 0x30..0x39 ||
            c == '-' || c == '_' || c == '.' || c == '~'
        ) append(c)
        else append('%').append(b.toUByte().toString(16).uppercase())
    }
}
