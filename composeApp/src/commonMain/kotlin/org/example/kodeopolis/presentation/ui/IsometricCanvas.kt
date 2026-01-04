package org.example.kodeopolis.presentation.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.math.IsometricProjector
import kotlin.text.toFloat

@Composable
fun IsometricCanvas(
    rootDistrict: District,
    selectedId: String?,
    onSelect:(String?)-> Unit,
    modifier: Modifier= Modifier
){
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val projector = remember { IsometricProjector() }
    var canvasCenter by remember { mutableStateOf(Offset.Zero) }
    val textMeasurer= rememberTextMeasurer()
    val render = remember(rootDistrict) {
        val flatList=mutableListOf<Building>()
        fun traverse(node: District){
            node.children.forEach {
                if(it is Building) flatList.add(it)
                else if(it is District) traverse(it)
            }
        }
        traverse(rootDistrict)
        flatList.sortedBy { it.position.x+it.position.y }
    }
    Canvas(
        modifier=Modifier
            .fillMaxSize()
            .pointerInput(Unit){
                detectTransformGestures {_,pan,zoomChange,_ ->
                    zoom=(zoom*zoomChange).coerceIn(0.2f,5f)
                    offset+=pan
                }
            }
            .pointerInput(Unit){
                detectTapGestures {
                    val localX=(it.x-canvasCenter.x-offset.x)/zoom
                    val localY=(it.y-canvasCenter.y-offset.y)/zoom
                    val gridPoint=projector.unproject(localX,localY)
                    val clickedNode=render.findLast {it->
                        it.position.x==gridPoint.x && it.position.y==gridPoint.y
                    }
                    onSelect(clickedNode?.id?.value)
                }
            }
    ){
        withTransform({
            translate(offset.x+center.x, offset.y+center.y)
            scale(zoom,zoom)
        }){
            render.forEach {
                val isSelected=it.id.value==selectedId
                drawIsometricBuilding(
                    projector,
                    it,
                    isSelected,
                    textMeasurer
                )
            }
        }
    }
}

fun DrawScope.drawIsometricBuilding(
    projector: IsometricProjector,
    building: Building,
    isSelected: Boolean,
    textMeasurer: TextMeasurer
){
    val x = building.position.x.toFloat()
    val y = building.position.y.toFloat()
    val z = building.dimensions.height
    val w = building.dimensions.width.toFloat()
    val d = building.dimensions.depth.toFloat()

    val baseColor=if(isSelected) Color.Yellow else building.color

    val roofP1 = projector.project(x, y, z)
    val roofP2 = projector.project(x + w, y, z)
    val roofP3 = projector.project(x + w, y + d, z)
    val roofP4 = projector.project(x, y + d, z)

    val roofPath = Path().apply {
        moveTo(roofP1.x, roofP1.y)
        lineTo(roofP2.x, roofP2.y)
        lineTo(roofP3.x, roofP3.y)
        lineTo(roofP4.x, roofP4.y)
        close()
    }
    drawPath(roofPath, building.color)
    val rightP2 = projector.project(x + w, y, 0f)
    val rightP3 = projector.project(x + w, y + d, 0f)

    val rightPath = Path().apply {
        moveTo(roofP2.x, roofP2.y)
        lineTo(rightP2.x, rightP2.y)
        lineTo(rightP3.x, rightP3.y)
        lineTo(roofP3.x, roofP3.y)
        close()
    }
    drawPath(rightPath, building.color.copy(alpha = 0.6f))

    val leftP2 = projector.project(x + w, y + d, 0f)
    val leftP3 = projector.project(x, y + d, 0f)

    val leftPath = Path().apply {
        moveTo(roofP3.x, roofP3.y)
        lineTo(leftP2.x, leftP2.y)
        lineTo(leftP3.x, leftP3.y)
        lineTo(roofP4.x, roofP4.y)
        close()
    }
    drawPath(leftPath, building.color.copy(alpha = 0.8f))
    if(isSelected||w>=2){
        val textLayout=textMeasurer.measure(
            text=building.name,
            style=TextStyle(color = Color.White, fontSize = 10.sp)
        )
        drawText(
            textLayout,
            topLeft = Offset(roofP1.x, roofP1.y-15f)
        )
    }
}