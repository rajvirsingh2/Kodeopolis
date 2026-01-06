package org.example.kodeopolis.ui.components

import androidx.compose.ui.geometry.Offset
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
import org.example.kodeopolis.ui.theme.CityColor

fun DrawScope.drawFancyBuilding(
    projector: IsometricProjector,
    building: Building,
    isSelected: Boolean,
    isHovered: Boolean,
    textMeasurer: TextMeasurer
){
    val x=building.position.x.toFloat()
    val y=building.position.y.toFloat()
    val z=building.dimensions.height
    val w=building.dimensions.width.toFloat()
    val d=building.dimensions.depth.toFloat()

    val baseP1 = projector.project(x, y, 0f)
    val baseP2 = projector.project(x + w, y, 0f)
    val baseP3 = projector.project(x + w, y + d, 0f)
    val baseP4 = projector.project(x, y + d, 0f)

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

    val rightFacePath = Path().apply {
        moveTo(roofP2.x, roofP2.y)
        lineTo(baseP2.x, baseP2.y)
        lineTo(baseP3.x, baseP3.y)
        lineTo(roofP3.x, roofP3.y)
        close()
    }

    val leftFacePath = Path().apply {
        moveTo(roofP3.x, roofP3.y)
        lineTo(baseP3.x, baseP3.y)
        lineTo(baseP4.x, baseP4.y)
        lineTo(roofP4.x, roofP4.y)
        close()
    }

    val baseColor=building.color
    val roofBrush=Brush.linearGradient(
        colors = listOf(baseColor.copy(alpha = 0.9f), baseColor),
        start = roofP1,
        end = roofP3
    )
    val rightBrush = Brush.verticalGradient(
        colors = listOf(baseColor.copy(alpha = 0.4f), baseColor.copy(alpha = 0.1f)),
        startY = roofP2.y,
        endY = baseP2.y
    )
    val leftBrush = Brush.verticalGradient(
        colors = listOf(baseColor.copy(alpha = 0.6f), baseColor.copy(alpha = 0.3f)),
        startY = roofP3.y,
        endY = baseP3.y
    )
    drawPath(rightFacePath, rightBrush)
    drawPath(leftFacePath, leftBrush)
    drawPath(roofPath, roofBrush)

    if(isSelected || isHovered){
        val highlight=if(isSelected) CityColor.SelectionOutline else CityColor.HoverGlow
        drawPath(
            roofPath,
            color = highlight,
            style = Stroke(width = if (isSelected) 3f else 1.5f)
        )
        drawLine(highlight, roofP2, baseP2, strokeWidth = 1f)
        drawLine(highlight, roofP3, baseP3, strokeWidth = 1f)
        drawLine(highlight, roofP4, baseP4, strokeWidth = 1f)
    }

    if(isSelected){
        val textLayout=textMeasurer.measure(
            text = building.name,
            style = TextStyle(
                color = Color.White,
                fontSize = 12.sp,
                background = Color.Black.copy(alpha = 0.7f)
            )
        )
        drawText(
            textLayout,
            topLeft = Offset(roofP1.x-textLayout.size.width/2+10,roofP1.y-20)
        )
    }
}