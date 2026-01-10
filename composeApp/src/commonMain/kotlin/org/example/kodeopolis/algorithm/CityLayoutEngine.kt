//package org.example.kodeopolis.algorithm
//
//import androidx.compose.ui.graphics.Color
//import org.example.kodeopolis.domain.model.Building
//import org.example.kodeopolis.domain.model.CityNode
//import org.example.kodeopolis.domain.model.Dimensions
//import org.example.kodeopolis.domain.model.District
//import org.example.kodeopolis.domain.model.GridPoint
//import org.example.kodeopolis.domain.model.NodeId
//
//object CityLayoutEngine {
//    fun generateCity(nodeCount:Int): District{
//        val building=(1..nodeCount).map {
//            val width=(1..3).random()
//            val depth=(1..3).random()
//            val height=(1..10).random()*10f
//
//            val color= lerpColor(Color(0xFF448AFF), Color(0xFFFF5252), height/100f)
//            Building(
//                id = NodeId("b_$it"),
//                name = "Class_$it",
//                position = GridPoint(0,0),
//                dimensions = Dimensions(width,height,depth),
//                color,
//                complexity = height.toInt()
//            )
//        }
//        return packDistrict(building)
//    }
//
//    private fun packDistrict(nodes: List<Building>): District{
//        val sort=nodes.sortedByDescending { it.dimensions.width*it.dimensions.depth }
//        val pack=mutableListOf<CityNode>()
//        var cursorX=0
//        var cursorY=0
//        var maxHeightInRow=0
//        val maxWidth=20
//
//        sort.forEach {
//            if(cursorX+it.dimensions.width>maxWidth){
//                cursorX=0
//                cursorY+=maxHeightInRow
//                maxHeightInRow=0
//            }
//            pack.add(it.copy(position = GridPoint(cursorX,cursorY)))
//            cursorX+=it.dimensions.width
//            maxHeightInRow=maxOf(maxHeightInRow, it.dimensions.depth)
//        }
//        val totalDepth=cursorY+maxHeightInRow
//        return District(
//            NodeId("root"),
//            "Root Module",
//            GridPoint(0,0),
//            Dimensions(maxWidth,0f,totalDepth),
//            pack,
//            Color.DarkGray
//        )
//    }
//    private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
//        return Color(
//            red = start.red + (end.red - start.red) * fraction,
//            green = start.green + (end.green - start.green) * fraction,
//            blue = start.blue + (end.blue - start.blue) * fraction,
//            alpha = 1f
//        )
//    }
//}