package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.Matrix
import com.github.tianjicun.geometry.Vector
import com.github.tianjicun.geometry.matrixOf
import com.github.tianjicun.geometry.vectorOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.math.max
import kotlin.math.min

class TriangleRasterizer(
    private val viewport: Matrix,
    private val zBuffer: DoubleArray,
) : IRasterizer {

    override fun <ColorType> rasterize(
        vertices: Array<Vector>, fragmentShader: IFragmentShader<ColorType>, frameBuffer: IFrameBuffer<ColorType>
    ) {
        check(vertices.size == 3) {
            "Unexpected number of vertices: ${vertices.size}"
        }
        // Normalized device coordinates
        val ndc = arrayOf(
            vertices[0] / vertices[0].w,
            vertices[1] / vertices[1].w,
            vertices[2] / vertices[2].w,
        )
        val screen = arrayOf(
            (viewport * ndc[0]).xy,
            (viewport * ndc[1]).xy,
            (viewport * ndc[2]).xy,
        )
        val abc = matrixOf(
            vectorOf(screen[0].x, screen[0].y, 1.0),
            vectorOf(screen[1].x, screen[1].y, 1.0),
            vectorOf(screen[2].x, screen[2].y, 1.0),
        )

        // Backface culling plus discarding triangles that covers less than a pixel
        val minX = max(min(min(screen[0].x, screen[1].x), screen[2].x), 0.0).toInt()
        val maxX = min(
            max(max(screen[0].x, screen[1].x), screen[2].x), (frameBuffer.width - 1).toDouble()
        ).toInt()
        val minY = max(min(min(screen[0].y, screen[1].y), screen[2].y), 0.0).toInt()
        val maxY = min(
            max(max(screen[0].y, screen[1].y), screen[2].y), (frameBuffer.height - 1).toDouble()
        ).toInt()

        runBlocking {
            for (x in minX..maxX) {
                for (y in minY..maxY) {
                    // Launch a coroutine for each fragment to simulate parallel rendering pipelines
                    launch(Dispatchers.Default) {
                        val bcScreen = abc.invertTranspose() * vectorOf(x.toDouble(), y.toDouble(), 1.0)
                        // Pixel outside the triangle
                        if (bcScreen.x < 0 || bcScreen.y < 0 || bcScreen.z < 0) return@launch
                        // Linear interpolation of depth
                        val z = bcScreen * vectorOf(ndc[0].z, ndc[1].z, ndc[2].z)
                        val zPosition = x + y * frameBuffer.width
                        // backface culling
                        if (z <= zBuffer[zPosition]) return@launch

                        val bcClip = Vector(3) { i ->
                            bcScreen[i] / vertices[i].w
                        }
                        fragmentShader.fragment(
                            bcClip / (bcClip.x + bcClip.y + bcClip.z)
                        )?.let { color ->
                            zBuffer[zPosition] = z
                            frameBuffer.setColor(x, y, color)
                        }
                    }
                }
            }
        }
    }
}