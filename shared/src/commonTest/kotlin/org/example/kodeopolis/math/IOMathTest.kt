package org.example.kodeopolis.math

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals

class IOMathTest {
    @Test
    fun `test grid to screen projection at origin`(){
        val projector= IsometricProjector(tileWidth = 64f)
        val res=projector.project(0f,0f,0f)
        assertEquals(Offset(0f,0f),res)
    }

    @Test
    fun `test projection 2 to 1 ratio`() {
        val projector = IsometricProjector(tileWidth = 64f)
        val result = projector.project(gridX = 1f, gridY = 0f, gridZ = 0f)
        assertEquals(32f, result.x)
        assertEquals(16f, result.y)
    }
}