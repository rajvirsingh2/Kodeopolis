package org.example.kodeopolis.domain.model

import androidx.compose.ui.graphics.Color

data class NodeId(val value: String)
data class GridPoint(val x: Int, val y: Int)
data class Dimensions(val width:Int, val height:Float, val depth:Int)

sealed interface CityNode{
    val id: NodeId
    val name: String
    val position: GridPoint
    val dimensions: Dimensions
}

data class Building(
    override val id: NodeId,
    override val name: String,
    override val position: GridPoint,
    override val dimensions: Dimensions,
    val color: Color,
    val complexity: Int
): CityNode

data class District(
    override val id: NodeId,
    override val name: String,
    override val position: GridPoint,
    override val dimensions: Dimensions,
    val children: List<CityNode>,
    val color: Color
): CityNode