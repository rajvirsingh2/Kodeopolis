package org.example.kodeopolis.algorithm

import androidx.compose.ui.graphics.Color
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.Dimensions
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.domain.model.GridPoint
import org.example.kodeopolis.domain.model.NodeId
import kotlin.math.*

object LayoutAlgorithm {

    //Arrange in square districts
    fun pack(
        id: NodeId,
        name: String,
        nodes: List<CityNode>,
        baseColor: Color
    ): District{
        val sorted=nodes.sortedByDescending { it.dimensions.width*it.dimensions.depth }

        val totalArea=sorted.sumOf { it.dimensions.width*it.dimensions.depth }
        val targetWidth= max(10, ceil(sqrt(totalArea.toDouble())).toInt())

        val packedChild=mutableListOf<CityNode>()
        var cursorX=0
        var cursorY=0
        var currentRowHeight=0
        var maxX=0
        sorted.forEach {
            if(cursorX+it.dimensions.width > targetWidth && cursorX>0){
                cursorX=0
                cursorY+=currentRowHeight
                currentRowHeight=0
            }
            val positionedNode=when(it){
                is Building-> it.copy(position = GridPoint(cursorX,cursorY))
                is District-> it.copy(position = GridPoint(cursorX,cursorY))
            }
            packedChild.add(positionedNode)
            cursorX+=it.dimensions.width
            currentRowHeight=max(currentRowHeight,it.dimensions.depth)
            maxX=max(maxX,cursorX)
        }
        val totalDepth=cursorY+currentRowHeight
        return District(
            id,
            name,
            GridPoint(0,0),
            Dimensions(max(maxX,5), 0f, max(totalDepth,5)),
            packedChild,
            baseColor
        )
    }
}