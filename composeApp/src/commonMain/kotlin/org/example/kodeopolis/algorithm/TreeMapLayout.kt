package org.example.kodeopolis.algorithm

import androidx.compose.ui.graphics.Color
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.Dimensions
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.domain.model.NodeId
import org.example.kodeopolis.domain.model.Point2D
import kotlin.math.max
import kotlin.math.sqrt

object TreeMapLayout {
    private const val BASE_PADDING=4f

    fun layout(
        id: String,
        node: List<CityNode>,
        x: Float,
        y: Float,
        width: Float,
        depthLevel: Int
    ): District{
        val total=node.sumOf { (it.dimensions.width*it.dimensions.depth).toDouble() }
        val side=sqrt(total).toFloat() + (node.size*BASE_PADDING)
        val actualWidth=max(width,side)
        var currX=x+BASE_PADDING
        var currY=y+BASE_PADDING
        var rowMaxH=0f
        var rightBound=x+actualWidth-BASE_PADDING

        val laidOutChild=node.map {
            val childW=it.dimensions.width
            val childD=it.dimensions.depth
            if(currX+childW>rightBound){
                currX=x+BASE_PADDING
                currY+=rowMaxH+BASE_PADDING
                rowMaxH=0f
            }
            val positionedNode=when(it){
                is District -> layout(
                    id = it.id.value,
                    node = it.children,
                    x = currX,
                    y = currY,
                    width = childW,
                    depthLevel = depthLevel+1
                )
                is Building -> it.copy(
                    position = Point2D(currX,currY),
                    depth = depthLevel
                )
            }
            currX+=childW+BASE_PADDING
            rowMaxH=max(rowMaxH,childD)
            positionedNode
        }
        val totalDepth = (currY+rowMaxH+BASE_PADDING)-y
        return District(
            id = NodeId(id),
            name = "Zone $depthLevel",
            position = Point2D(x,y),
            dimensions = Dimensions(actualWidth, totalDepth,2f),
            depth = depthLevel,
            color = getZoneColor(depthLevel),
            children = laidOutChild
        )
    }
}

private fun getZoneColor(depth: Int): Color {
    return when(depth % 4) {
        0 -> Color(0xFF111111)
        1 -> Color(0xFF1A1A1A)
        2 -> Color(0xFF222222)
        else -> Color(0xFF2D2D2D)
    }
}