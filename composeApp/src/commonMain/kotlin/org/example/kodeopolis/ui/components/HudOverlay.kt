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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.ui.theme.CyberpunkColors

@Composable
fun HudOverlay(
    selectedBuilding: Building?,
    modifier: Modifier= Modifier
){
    AnimatedVisibility(
        visible = selectedBuilding!=null,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
        modifier = modifier
    ){
        selectedBuilding?.let {
            Box(
                modifier= Modifier
                    .width(300.dp)
                    .border(1.dp, CyberpunkColors.NeonBlue, CutCornerShape(topEnd = 20.dp))
                    .background(Color.Black.copy(0.8f), CutCornerShape(topEnd = 20.dp))
                    .padding(16.dp)
            ){
                Column {
                    Text(
                        "ENTITY_DETAILS //",
                        color = CyberpunkColors.NeonBlue,
                        fontSize = 10.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        it.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(12.dp))
                    HudRow("METRIC_LOC", it.complexity.toString())
                    HudRow("METRIC_HGT", it.complexity.toString())
                    HudRow("GRID_POS", "[${it.position.x}, ${it.position.y}]")
                }
            }
        }
    }
}

@Composable
fun HudRow(label: String, value: String){
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ){
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = CyberpunkColors.NeonGreen, fontSize = 12.sp)
    }
}