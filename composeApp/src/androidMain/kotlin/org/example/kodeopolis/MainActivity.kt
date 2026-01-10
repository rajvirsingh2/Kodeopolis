package org.example.kodeopolis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.kodeopolis.ui.CityScreen
import org.example.kodeopolis.ui.FilePickerFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            CityScreen(filePicker = FilePickerFactory())
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}