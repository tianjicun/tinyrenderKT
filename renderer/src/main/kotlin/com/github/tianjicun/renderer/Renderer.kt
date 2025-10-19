package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.*

class Renderer {

    private val triangleRasterizer: IRasterizer by lazy {
        TriangleRasterizer(viewport, zBuffer)
    }

    lateinit var modelView: Matrix
        private set

    lateinit var perspective: Matrix
        private set

    lateinit var viewport: Matrix
        private set

    lateinit var zBuffer: DoubleArray
        private set

    /**
     * Establish ModelViewPerspective from eye, center, up vectors.
     */
    fun lookAt(eye: Vector, center: Vector, up: Vector) {
        check(eye.size == 3 && center.size == 3 && up.size == 3) {
            "Eye, center, up vectors must be 3-dimensional!"
        }
        val n = (eye - center).normalized()
        val l = up.cross(n).normalized()
        val m = n.cross(l).normalized()
        modelView = matrixOf(
            vectorOf(l.x, l.y, l.z, 0.0),
            vectorOf(m.x, m.y, m.z, 0.0),
            vectorOf(n.x, n.y, n.z, 0.0),
            vectorOf(0.0, 0.0, 0.0, 1.0),
        ) * matrixOf(
            vectorOf(1.0, 0.0, 0.0, -center.x),
            vectorOf(0.0, 1.0, 0.0, -center.y),
            vectorOf(0.0, 0.0, 1.0, -center.z),
            vectorOf(0.0, 0.0, 0.0, 1.0),
        )
        val focalDistance = (eye - center).norm()
        perspective = matrixOf(
            vectorOf(1.0, 0.0, 0.0, 0.0),
            vectorOf(0.0, 1.0, 0.0, 0.0),
            vectorOf(0.0, 0.0, 1.0, 0.0),
            vectorOf(0.0, 0.0, -1.0 / focalDistance, 1.0),
        )
    }

    fun initViewport(x: Int, y: Int, width: Int, height: Int) {
        viewport = matrixOf(
            vectorOf(width.toDouble() / 2, 0.0, 0.0, width.toDouble() / 2 + x),
            vectorOf(0.0, height.toDouble() / 2, 0.0, height.toDouble() / 2 + y),
            vectorOf(0.0, 0.0, 1.0, 0.0),
            vectorOf(0.0, 0.0, 0.0, 1.0),
        )
    }

    fun initZBuffer(width: Int, height: Int) {
        zBuffer = DoubleArray(width * height) { _ -> -1000.0 }
    }

    fun <ColorType> drawTriangle(
        faceId: Int,
        vertexShader: IVertexShader,
        fragmentShader: IFragmentShader<ColorType>,
        framebuffer: IFrameBuffer<ColorType>
    ) {
        triangleRasterizer.rasterize(
            arrayOf(
                vertexShader.vertex(faceId, 0),
                vertexShader.vertex(faceId, 1),
                vertexShader.vertex(faceId, 2),
            ), fragmentShader, framebuffer
        )
    }
}

internal val Default = Renderer()

fun defaultRenderer(block: Renderer.() -> Unit) {
    Default.block()
}