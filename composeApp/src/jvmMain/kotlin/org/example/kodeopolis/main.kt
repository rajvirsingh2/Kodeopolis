package org.example.kodeopolis

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.kodeopolis.ui.CityScreen
import org.example.kodeopolis.ui.FilePickerFactory

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Kodeopolis-3D code visualizer",
    ) {
        CityScreen(filePicker = FilePickerFactory())
    }
}