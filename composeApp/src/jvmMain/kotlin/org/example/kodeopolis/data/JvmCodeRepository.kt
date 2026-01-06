package org.example.kodeopolis.data

import androidx.compose.ui.graphics.Color
import org.example.kodeopolis.algorithm.LayoutAlgorithm
import org.example.kodeopolis.domain.model.Building
import org.example.kodeopolis.domain.model.CityNode
import org.example.kodeopolis.domain.model.Dimensions
import org.example.kodeopolis.domain.model.District
import org.example.kodeopolis.domain.model.GridPoint
import org.example.kodeopolis.domain.model.NodeId
import org.example.kodeopolis.domain.repository.CodeRepository
import java.io.File
import kotlin.math.sqrt

class JvmCodeRepository: CodeRepository {
    override suspend fun analyzeProject(path: String): District {
        val rootFile= File(path)
        if(!rootFile.exists()){
            return LayoutAlgorithm.pack(NodeId("err"), "Path not found", emptyList(), Color.Red)
        }
        return parseDirectory(rootFile,0)
    }

    private fun parseDirectory(dir: File, depth:Int): District{
        val child=mutableListOf<CityNode>()
        val files=dir.listFiles()?:emptyArray()

        files.forEach {
            if(it.isDirectory){
                if(!it.name.startsWith(".")){
                    child.add(parseDirectory(it, depth+1))
                }
            }else{
                val building=analyzeFile(it)
                if(building!=null){
                    child.add(building)
                }
            }
        }
        val distinctColor=Color(0xFF2D2D2D)
        return LayoutAlgorithm.pack(
            NodeId(dir.absolutePath),
            dir.name,
            child,
            distinctColor
        )
    }

    private fun analyzeFile(file:File): Building? {
        val extension=file.extension.lowercase()
        if(extension !in  setOf("kt", "java", "xml", "kts")) return null
        val lines=try { file.readLines() } catch (e: Exception) { emptyList() }
        val loc=lines.size
        if(loc==0) return null
        val height=(loc/5f).coerceIn(1f,100f)
        val complexity=lines.count{it.contains("fun ") || it.contains("import ")}
        val baseSize=(sqrt(complexity.toFloat()).toInt()).coerceIn(2,6)
        val color=when{
            loc>500->Color(0xFFFF5252)
            loc>200->Color(0xFFFFAB40)
            else->Color(0xFF40C4FF)
        }
        return Building(
            id = NodeId(file.absolutePath),
            name = file.name,
            position = GridPoint(0, 0),
            dimensions = Dimensions(baseSize, height, baseSize),
            color = color,
            complexity = loc
        )
    }
}