package org.example.kodeopolis.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.kodeopolis.algorithm.TreeMapLayout
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.Dimensions
import org.example.kodeopolis.domain.model.NodeId
import org.example.kodeopolis.domain.model.Point2D
import org.example.kodeopolis.ui.components.CityMap

@Composable
fun MainScreen(){
    val cityData= remember{
        TreeMapLayout.layout(
            id = "root",
            node = generateMockNodes(),
            x = 0f,
            y = 0f,
            width = 100f,
            depthLevel = 0
        )
    }
    var selectedId by remember { mutableStateOf<NodeId?>(null) }
    var selectedInfo by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        CityMap(
            rootDistrict = cityData,
            selectedId = selectedId,
            onSelect = { id ->
                selectedId = id
                selectedInfo = id?.value?: ""
            }
        )

        // HUD / Overlay
        if (selectedId!= null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(20.dp)
                    .fillMaxWidth(0.8f),
                color = Color.Black.copy(alpha = 0.8f),
                shape = MaterialTheme.shapes.large,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Cyan)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("SELECTED NODE", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                    Text(selectedInfo, color = Color.White, style = MaterialTheme.typography.headlineSmall)
                }
            }
        }

        Text(
            "KODEOPOLIS // ISO-VIEW",
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
            color = Color.White.copy(0.5f)
        )
    }
}

fun generateMockNodes(): List<CityNode> {
    val buildings = (1..50).map {
        Building(
            id = NodeId("Class $it"),
            name = "Service $it",
            position = Point2D(0f, 0f), // Layout will fix
            dimensions = Dimensions(
                (2..5).random().toFloat(),
                (2..5).random().toFloat(),
                (5..50).random().toFloat()
            ),
            depth = 1,
            color = Color(0xFF448AFF),
            metrics = "LOC: 100"
        )
    }
    return buildings
}