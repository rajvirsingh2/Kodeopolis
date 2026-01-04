package org.example.kodeopolis.data

import androidx.compose.ui.graphics.Color
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.Dimensions
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.domain.model.GridPoint
import org.example.kodeopolis.domain.model.NodeId
import org.example.kodeopolis.domain.repository.CodeRepository
import java.io.File

class RealCodeRepository: CodeRepository {
    override suspend fun analyzeProject(path: String): District {
        val rootFile= File(path)
        return parseDirectory(rootFile,0)
    }

    private fun parseDirectory(dir: File, depth:Int): District{
        val child=mutableListOf<CityNode>()
        val files=dir.listFiles()?:emptyArray()

        files.forEach {
            if(it.isDirectory){
                if(!it.name.startsWith(".")){
                    child.add(parseDirectory(it, depth+1))
                }else if(it.extension=="kt"||it.extension=="java"){
                    val lines=it.readLines().size
                    val height=(lines/10f).coerceIn(1f,150f)

                    child.add(
                        Building(
                            id = NodeId(it.absolutePath),
                            name = it.name,
                            position = GridPoint(0, 0),
                            dimensions = Dimensions(2, height, 2),
                            color = Color(0xFF448AFF),
                            complexity = lines
                        )
                    )
                }
            }
        }
        return packNode(
            id = NodeId(dir.absolutePath),
            name = dir.name,
            nodes = child
        )
    }

    private fun packNode(id: NodeId, name: String, nodes:List<CityNode>): District{
        return District(id, name, GridPoint(0,0), Dimensions(10,0f,10), nodes, Color.Gray)
    }
}