package org.example.kodeopolis

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.kodeopolis.ui.CityScreen

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Kodeopolis",
    ) {
        CityScreen()
    }
}