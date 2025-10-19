package com.github.tianjicun.tinyrenderer

import com.github.tianjicun.geometry.Matrix
import com.github.tianjicun.geometry.Vector
import com.github.tianjicun.geometry.vectorOf
import com.github.tianjicun.renderer.IFragmentShader
import com.github.tianjicun.renderer.IVertexShader
import com.github.tianjicun.renderer.Renderer
import com.github.tianjicun.tgaimage.TgaColor

/**
 * Dummy shader that draws a triangle for debugging purposes.
 */
class DummyShader(renderer: Renderer) : IVertexShader, IFragmentShader<TgaColor> {
    private val perspective: Matrix = renderer.perspective

    private val modelView: Matrix = renderer.modelView

    override fun fragment(bar: Vector): TgaColor {
        return TgaColor(255, 255, 255, 255).apply {
            forEachChannel { channel, value ->
                set(channel, (bar[channel] * value).toInt())
            }
        }
    }

    override fun vertex(faceId: Int, vertexId: Int): Vector {
        val vertex = when (vertexId) {
            0 -> vectorOf(0.5, 0.5, 1.0, 1.0)
            1 -> vectorOf(-0.5, -0.5, 1.0, 1.0)
            else -> vectorOf(-0.5, 0.5, 1.0, 1.0)
        }
        return (perspective * modelView * vertex)
    }
}