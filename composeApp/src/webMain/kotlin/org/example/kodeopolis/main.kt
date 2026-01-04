package org.example.kodeopolis

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import org.example.kodeopolis.ui.CityScreen

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        CityScreen()
    }
}