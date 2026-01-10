package org.example.kodeopolis.ui.components

import androidx.compose.ui.geometry.Offset
import org.example.kodeopolis.domain.model.Point2D

data class CameraState(
    val zoom: Float=0.5f,
    val pan: Offset=Offset.Zero
)

const val TILE_W = 64f
const val TILE_H = 32f

object IsometricMath{

    fun toScreen(gridX: Float, gridY: Float, gridZ: Float): Offset{
        val sx = (gridX-gridY)*TILE_W*0.5f
        val sy = (gridX+gridY)*TILE_H*0.5f-(gridZ*TILE_H)
        return Offset(sx,sy)
    }

    fun toGrid(screenX: Float, screenY: Float): Point2D{
        val normX=screenX/(TILE_H*0.5f)
        val normY=screenY/(TILE_W*0.5f)

        val gridX=(normY+normY)*0.5f
        val gridY=(normY-normX)*0.5f
        return Point2D(gridX,gridY)
    }
}