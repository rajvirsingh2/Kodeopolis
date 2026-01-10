@file:Suppress("CAST_NEVER_SUCCEEDS", "EQUALITY_NOT_APPLICABLE_WARNING")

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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.rememberTextMeasurer
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.math.IsometricProjector
import org.example.kodeopolis.ui.components.CameraController
import org.example.kodeopolis.ui.components.drawCyberpunkBuilding
import org.example.kodeopolis.ui.components.drawFancyBuilding
import org.example.kodeopolis.ui.components.hitTest
import org.example.kodeopolis.ui.theme.CityColor

@Composable
fun IsometricCanvas(
    rootDistrict: District,
    selectedId: String?,
    onSelect:(String?)-> Unit
){
    val camera = remember { CameraController() }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val projector = remember { IsometricProjector() }
    var hovered by remember { mutableStateOf<String?>(null) }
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
                detectTransformGestures {centroid, pan, zoom, _ ->
                    camera.onDrag(pan)
                    camera.onZoom(zoom, centroid)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures {
                    val worldPoint = camera.screenToWorld(it)
                    val clicked = render.asReversed().find { building ->
                        building.hitTest(worldPoint, projector)
                    }
                    onSelect(clicked as? String)
                }
            }
    ){
        translate(camera.offset.x, camera.offset.y){
            scale(camera.scale, pivot = Offset.Zero){
                render.forEach {
                    drawCyberpunkBuilding(
                        projector,
                        it,
                        camera,
                        it.id.value==selectedId,
                        textMeasurer
                    )
                }
            }
        }
    }
}

//private fun hitTest(
//    screenPos: Offset,
//    pan: Offset,
//    zoom: Float,
//    center: Offset,
//    projector: IsometricProjector,
//    buildings: List<Building>
//): Building?{
//    val localX = (screenPos.x - center.x - pan.x) / zoom
//    val localY = (screenPos.y - center.y - pan.y) / zoom
//    val gridPt = projector.unproject(localX, localY)
//
//    return buildings.findLast {
//        it.position.x == gridPt.x && it.position.y == gridPt.y
//    }
//}