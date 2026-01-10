package org.example.kodeopolis.data

import androidx.compose.ui.graphics.Color
import org.example.kodeopolis.algorithm.TreeMapLayout
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.Dimensions
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.domain.model.GridPoint
import org.example.kodeopolis.domain.model.NodeId
import org.example.kodeopolis.domain.model.Point2D
import org.example.kodeopolis.domain.repository.CodeRepository
import java.io.File
import kotlin.math.log2
import kotlin.math.sqrt

class JvmCodeRepository: CodeRepository {
    override suspend fun analyzeProject(path: String): District {
        val rootFile= File(path)
        return parseDirectory(rootFile,0,0f,0f,100f)
    }

    private fun parseDirectory(dir: File, depth:Int, x: Float, y: Float, width: Float): District{
        val child=mutableListOf<CityNode>()
        val files=dir.listFiles()?:emptyArray()

        files.forEach {
            if(it.isDirectory){
                if(!it.name.startsWith(".") && it.name!="build"){
                    child.add(
                        District(
                            id= NodeId(it.absolutePath),
                            name = it.name,
                            position = Point2D(0f,0f,),
                            dimensions = Dimensions(0f,0f,0f),
                            depth = depth+1,
                            color = Color.Unspecified,
                            children = emptyList()
                        )
                    )
                }
            }else{
                val building=analyzeFile(it,depth+1)
                if(building!=null){
                    child.add(building)
                }
            }
        }
        val distinctColor=Color(0xFF2D2D2D)
        val district = TreeMapLayout.layout(
            id=dir.absolutePath,
            node = child,
            x=x,
            y=y,
            width=width,
            depthLevel = depth
        )
        val resolvedChildren=district.children.map {
            if(it is District){
                val childFile = File(it.id.value)
                parseDirectory(
                    dir=childFile,
                    depth=depth+1,
                    x=it.position.x,
                    y=it.position.y,
                    width=it.dimensions.width
                )
            }else{
                it
            }
        }
        return district.copy(children = resolvedChildren)
    }

    private fun analyzeFile(file:File, depth: Int): Building? {
        val extension=file.extension.lowercase()
        if(extension !in  setOf("kt", "java", "xml", "kts", "swift", "c", "cpp")) return null
        val lines=try { file.readLines() } catch (e: Exception) { emptyList() }
        val loc=lines.size
        if(loc==0) return null
        val height= log2(loc.toFloat()+1)*10f
        val baseSize=10f
        val color=when{
            loc>500->Color(0xFFFF5252)
            loc>200->Color(0xFFFFAB40)
            else->Color(0xFF40C4FF)
        }
        return Building(
            id = NodeId(file.absolutePath),
            name = file.name,
            position = Point2D(0f, 0f-0),
            dimensions = Dimensions(baseSize, height, baseSize),
            color = color,
            metrics = "$lines LOC",
            depth = depth
        )
    }
}