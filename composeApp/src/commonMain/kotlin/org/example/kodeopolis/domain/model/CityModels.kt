package org.example.kodeopolis.domain.model

import androidx.compose.ui.graphics.Color

data class NodeId(val value: String)
data class GridPoint(val x: Int, val y: Int)
data class Dimensions(val width: Float, val height: Float, val depth: Float)
data class Point2D(val x: Float, val y: Float)

sealed interface CityNode{
    val id: NodeId
    val name: String
    val position: Point2D
    val dimensions: Dimensions
    val depth: Int
    val color: Color
}

data class Building(
    override val id: NodeId,
    override val name: String,
    override val position: Point2D,
    override val dimensions: Dimensions,
    override val depth: Int,
    override val color: Color,
    val metrics: String
) : CityNode

data class District(
    override val id: NodeId,
    override val name: String,
    override val position: Point2D,
    override val dimensions: Dimensions,
    override val depth: Int,
    override val color: Color,
    val children: List<CityNode>
) : CityNode