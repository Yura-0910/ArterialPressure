package ru.lainer.arterialpressure0001

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ArterialPressure0001",
    ) {
        App()
    }
}