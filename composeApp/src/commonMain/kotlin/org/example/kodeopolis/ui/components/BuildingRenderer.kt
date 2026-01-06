package org.example.kodeopolis.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.sp
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.math.IsometricProjector
import org.example.kodeopolis.ui.theme.CyberpunkColors


private val roofPath = Path()
private val leftPath = Path()
private val rightPath = Path()

fun DrawScope.drawCyberpunkBuilding(
    projector: IsometricProjector,
    building: Building,
    camera: CameraController,
    isSelected: Boolean,
    textMeasurer: TextMeasurer
){
    val x=building.position.x.toFloat()
    val y=building.position.y.toFloat()
    val z=building.dimensions.height
    val w=building.dimensions.width.toFloat()
    val d=building.dimensions.depth.toFloat()

    val roofP1=projector.project(x,y,z)
    val roofP2=projector.project(x+w, y,z)
    val roofP3=projector.project(x+w, y+d, z)
    val roofP4=projector.project(x,y+d,z)

    val baseP1=projector.project(x,y,z)
    val baseP2=projector.project(x+w, y, 0f)
    val baseP3=projector.project(x+w,y+d,0f)
    val baseP4=projector.project(x,y+d,0f)

    roofPath.rewind()
    roofPath.moveTo(roofP1.x, roofP1.y)
    roofPath.lineTo(roofP2.x,roofP2.y)
    roofPath.lineTo(roofP3.x,roofP3.y)
    roofPath.lineTo(roofP4.x,roofP4.y)
    roofPath.close()

    rightPath.rewind()
    rightPath.moveTo(roofP2.x,roofP2.y)
    rightPath.lineTo(baseP2.x,baseP2.y)
    rightPath.lineTo(baseP3.x,baseP3.y)
    rightPath.lineTo(roofP3.x,roofP3.y)
    rightPath.close()

    leftPath.rewind()
    leftPath.moveTo(roofP3.x,roofP3.y)
    leftPath.lineTo(baseP3.x,baseP3.y)
    leftPath.lineTo(baseP4.x,baseP4.y)
    leftPath.lineTo(roofP4.x,roofP4.y)
    leftPath.close()

    val isTall=z>50
    val topColor=if(isTall) CyberpunkColors.BuildingRedTop else CyberpunkColors.BuildingBlueTop
    val botColor=if(isTall) CyberpunkColors.BuildingRedBot else CyberpunkColors.BuildingBlueBot

    drawPath(
        path = rightPath,
        brush = Brush.verticalGradient(
            colors = listOf(topColor.copy(0.6f), botColor.copy(0.8f)),
            startY = roofP2.y,
            endY = baseP2.y
        )
    )

    drawPath(
        path = leftPath,
        brush = Brush.verticalGradient(
            colors = listOf(topColor.copy(0.8f), botColor),
            startY = roofP3.y,
            endY = baseP3.y
        )
    )

    drawPath(
        path = roofPath,
        color = if(isSelected) CyberpunkColors.NeonGold else topColor
    )

    if(isSelected){
        drawPath(roofPath, CyberpunkColors.NeonGold, style = Stroke(width = 2f/camera.scale))
        drawPath(rightPath,CyberpunkColors.NeonGold, style = Stroke(2f/camera.scale))
        drawPath(leftPath, CyberpunkColors.NeonGold, style = Stroke(2f/camera.scale))
    }

    if(camera.scale>0.8f || w>3){
        val fontSize=(12/camera.scale).coerceIn(8f,24f).sp
        val label=building.name.take(15)
        val measuredText=textMeasurer.measure(
            text = label,
            style = TextStyle(
                color = Color.White,
                fontSize = 10.sp,
                background = Color.Black.copy(0.5f)
            )
        )
        drawText(
            textLayoutResult = measuredText,
            topLeft = Offset(
                roofP1.x-measuredText.size.width/2,
                roofP1.y-measuredText.size.height-5
            )
        )
    }
}

fun Building.hitTest(
    clickPoint: Offset,
    projector: IsometricProjector
): Boolean{
    val gridRect = Rect(
        left = position.x.toFloat(),
        right = position.x.toFloat()*dimensions.width,
        top = position.y.toFloat(),
        bottom = position.y.toFloat()*dimensions.depth
    )
    val gridPoint = projector.unproject(clickPoint.x,clickPoint.y)
    return gridPoint.x>=gridRect.left && gridPoint.x < gridRect.right && gridPoint.y>=gridRect.top && gridPoint.y < gridRect.bottom
}