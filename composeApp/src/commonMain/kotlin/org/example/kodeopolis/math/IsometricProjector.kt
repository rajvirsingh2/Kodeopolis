package org.example.kodeopolis.math

import androidx.compose.ui.geometry.Offset
import org.example.kodeopolis.domain.model.GridPoint
import kotlin.math.floor

class IsometricProjector(private val tileWidth: Float=64f) {
    private val tileHeight=tileWidth/2f

    //Projects a 3-d point to 2-d screen
    fun project(gridX: Float, gridY: Float, gridZ: Float): Offset{
        val screenX=(gridX-gridY)*(tileWidth/2)
        val screenY=(gridX+gridY)*(tileWidth/2)-gridZ
        return Offset(screenX, screenY)
    }

    //Hit-testing
    fun unproject(screenX: Float, screenY: Float): GridPoint {
        val halfW=tileWidth/2f
        val halfH=tileHeight/2f
        val gridX=(screenY/halfH+screenX/halfW)/2f
        val gridY=(screenY/halfH-screenX/halfW)/2f
        return GridPoint(
            x=floor(gridX).toInt(),
            y=floor(gridY).toInt()
        )
    }
}