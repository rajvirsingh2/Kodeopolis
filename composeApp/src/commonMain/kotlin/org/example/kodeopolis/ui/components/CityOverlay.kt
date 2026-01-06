package org.example.kodeopolis.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.ui.theme.CityColor

@Composable
fun CityOverlay(
    selectedNode: CityNode?,
    modifier: Modifier= Modifier
) {
    AnimatedVisibility(
        visible = selectedNode!=null,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier
    ){
        selectedNode?.let {
            GlassCard{
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "CLASS_DEF",
                        style = MaterialTheme.typography.labelSmall,
                        color = CityColor.SelectionOutline
                    )
                    Text(
                        text = it.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))

                    HorizontalDivider(color = Color.Gray.copy(0.3f))
                    Spacer(Modifier.height(8.dp))

                    StatRow("Lines of Code", it.dimensions.height.toInt().toString())
                    StatRow("Complexity", "High")
                    StatRow("PathRow", it.id.value.takeLast(30)+"...")
                }
            }
        }
    }
}

@Composable
fun GlassCard(content: @Composable ()->Unit){
    Box(
        modifier = Modifier
            .width(320.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E2124).copy(0.95f),
                        Color(0xFF16181C).copy(0.95f)
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(0.1f),
                shape = RoundedCornerShape(12.dp)
            )
    ){
        content()
    }
}

@Composable
fun StatRow(label:String, value:String){
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
    }
}