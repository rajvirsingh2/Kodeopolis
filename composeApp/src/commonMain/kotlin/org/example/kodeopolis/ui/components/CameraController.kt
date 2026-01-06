package org.example.kodeopolis.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

class CameraController {
    var scale by mutableStateOf(1f)
    var offset by mutableStateOf(Offset.Zero)

    private val minScale=0.1f
    private val maxScale=5.0f

    fun onDrag(dragAmount: Offset){
        offset+=dragAmount
    }

    fun onZoom(zoomChange: Float, centroid: Offset){
        val oldScale=scale
        val newScale=(scale*zoomChange).coerceIn(minScale,maxScale)
        val scaleRatio=newScale/oldScale
        val newOffset=(offset-centroid)*scaleRatio+centroid

        scale=newScale
        offset=newOffset
    }

    fun screenToWorld(screenPoint: Offset): Offset{
        return (screenPoint-offset)/scale
    }
}