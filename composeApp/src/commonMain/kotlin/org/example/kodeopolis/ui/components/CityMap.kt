package org.example.kodeopolis.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.domain.model.NodeId
import org.example.kodeopolis.domain.model.Point2D

@Composable
fun CityMap(
    rootDistrict: District,
    selectedId: NodeId?,
    onSelect: (NodeId?) -> Unit
){
    var camera by remember { mutableStateOf(CameraState()) }
    val textMeasurer = rememberTextMeasurer()

    val render = remember(rootDistrict){
        val list = mutableListOf<CityNode>()
        fun collect(node: CityNode){
            list.add(node)
            if(node is District){
                node.children.forEach { collect(it) }
            }
        }
        collect(rootDistrict)
        list.sortedBy { it.position.x + it.position.y }
    }

    Canvas(
        Modifier.fillMaxSize().background(Color(0xFF050505))
            .pointerInput(Unit){
                detectTransformGestures { _, pan, zoom, _ ->
                    val newZoom = (camera.zoom*zoom).coerceIn(0.1f, 3f)
                    camera = camera.copy(
                        zoom=newZoom,
                        pan=camera.pan+pan
                    )
                }
            }
            .pointerInput(Unit){
                detectTapGestures { tapOffset ->
                    val worldX=(tapOffset.x-size.width/2-camera.pan.x)/camera.zoom
                    val worldY=(tapOffset.y-size.width/2-camera.pan.y)/camera.zoom
                    val gridPt=screenToGrid(worldX,worldY)
                    val clicked=render.asReversed().firstOrNull{ node->
                        val l = node.position.x
                        val t = node.position.y
                        val r = l+node.dimensions.width
                        val b = t+node.dimensions.depth
                        gridPt.x >= l && gridPt.x <= r && gridPt.y >= t && gridPt.y <= b
                    }
                    onSelect(clicked?.id)
                }
            }
    ){
        translate(camera.pan.x+size.width/2, camera.pan.y+size.height/2) {
            scale(camera.zoom, pivot = Offset.Zero){
                render.forEach { node ->
                    when(node){
                        is District -> drawDistrict(node)
                        is Building -> drawBuilding(
                            node,
                            node.id == selectedId,
                            textMeasurer,
                            camera.zoom>0.8f
                        )
                    }
                }
            }
        }
    }
}

fun DrawScope.drawDistrict(district: District) {
    drawIsoBlock(
        x = district.position.x,
        y = district.position.y,
        z = 0f,
        w = district.dimensions.width,
        d = district.dimensions.depth,
        h = 1f,
        color = district.color,
        isBorder = true
    )
}

fun DrawScope.drawBuilding(
    building: Building,
    isSelected: Boolean,
    textMeasurer: TextMeasurer,
    showLabel: Boolean
) {

    val color = if (isSelected) Color(0xFFFFD700) else building.color

    drawIsoBlock(
        x = building.position.x,
        y = building.position.y,
        z = 1f,
        w = building.dimensions.width,
        d = building.dimensions.depth,
        h = building.dimensions.height,
        color = color,
        isBorder = isSelected
    )

    if (showLabel) {
        val roofCenter = gridToScreen(
            building.position.x + building.dimensions.width / 2,
            building.position.y + building.dimensions.depth / 2,
            building.dimensions.height + 2f
        )

        val textLayout = textMeasurer.measure(
            text = building.name,
            style = TextStyle(color = Color.White, fontSize = 12.sp, background = Color.Black.copy(0.6f))
        )
        drawText(
            textLayout,
            topLeft = Offset(
                roofCenter.x - textLayout.size.width / 2,
                roofCenter.y - textLayout.size.height
            )
        )
    }
}

fun DrawScope.drawIsoBlock(
    x: Float, y: Float, z: Float,
    w: Float, d: Float, h: Float,
    color: Color,
    isBorder: Boolean
) {
    // Vertices
    val topFront = gridToScreen(x + w, y + d, z + h)
    val topBack = gridToScreen(x, y, z + h)
    val topLeft = gridToScreen(x, y + d, z + h)
    val topRight = gridToScreen(x + w, y, z + h)

    val bottomFront = gridToScreen(x + w, y + d, z)
    val bottomRight = gridToScreen(x + w, y, z)
    val bottomLeft = gridToScreen(x, y + d, z)

    // Roof
    val roofPath = Path().apply {
        moveTo(topFront.x, topFront.y)
        lineTo(topRight.x, topRight.y)
        lineTo(topBack.x, topBack.y)
        lineTo(topLeft.x, topLeft.y)
        close()
    }
    drawPath(roofPath, color)
    if (isBorder) drawPath(roofPath, Color.White.copy(0.5f), style = Stroke(2f))

    // Right Side
    val rightPath = Path().apply {
        moveTo(topFront.x, topFront.y)
        lineTo(topRight.x, topRight.y)
        lineTo(bottomRight.x, bottomRight.y)
        lineTo(bottomFront.x, bottomFront.y)
        close()
    }
    drawPath(rightPath, color.copy(alpha = color.alpha * 0.7f))

    // Left Side
    val leftPath = Path().apply {
        moveTo(topFront.x, topFront.y)
        lineTo(topLeft.x, topLeft.y)
        lineTo(bottomLeft.x, bottomLeft.y)
        lineTo(bottomFront.x, bottomFront.y)
        close()
    }
    drawPath(leftPath, color.copy(alpha = color.alpha * 0.5f))
}

fun gridToScreen(gx: Float, gy: Float, gz: Float): Offset {
    val sx = (gx - gy) * TILE_W * 0.5f
    val sy = (gx + gy) * TILE_H * 0.5f - (gz * TILE_H)
    return Offset(sx, sy)
}

fun screenToGrid(sx: Float, sy: Float): Point2D {
    val adjX = sx / (TILE_W * 0.5f)
    val adjY = sy / (TILE_H * 0.5f)
    val gx = (adjY + adjX) * 0.5f
    val gy = (adjY - adjX) * 0.5f
    return Point2D(gx, gy)
}