//import androidx.compose.ui.graphics.Color
//import org.example.kodeopolis.domain.model.Building
//import org.example.kodeopolis.domain.model.CityNode
//import org.example.kodeopolis.domain.model.Dimensions
//import org.example.kodeopolis.domain.model.District
//import org.example.kodeopolis.domain.model.GridPoint
//import org.example.kodeopolis.domain.model.NodeId
//import kotlin.math.ceil
//import kotlin.math.max
//import kotlin.math.sqrt
//
//object LayoutAlgorithm {
//    fun pack(
//        id: NodeId,
//        name: String,
//        nodes: List<CityNode>,
//        baseColor: Color
//    ): District{
//        val sorted = nodes.sortedByDescending { it.dimensions.width * it.dimensions.depth }
//
//        val total = sorted.sumOf { it.dimensions.width * it.dimensions.depth }
//        val target = max(10, ceil(sqrt(total.toDouble())).toInt())
//
//        val packChildren = mutableListOf<CityNode>()
//        var cursorX=0
//        var cursorY=0
//        var currentRowHeight=0
//        var max=0
//
//        sorted.forEach {
//            if(cursorX+it.dimensions.width>target && cursorX>0){
//                cursorX=0
//                cursorY+=currentRowHeight
//                currentRowHeight=0
//            }
//            val positioned=when(it){
//                is Building -> it.copy(position = GridPoint(cursorX,cursorY))
//                is District -> it.copy(position = GridPoint(cursorX,cursorY))
//            }
//            packChildren.add(positioned)
//            cursorX+=it.dimensions.width
//            currentRowHeight=max(currentRowHeight,it.dimensions.depth)
//            max=max(max,cursorX)
//        }
//        val totalDepth=cursorY+currentRowHeight
//        return District(
//            id,
//            name,
//            GridPoint(0,0),
//            Dimensions(max(max,5), 0f, max(totalDepth,5)),
//            packChildren,
//            baseColor
//        )
//    }
//}