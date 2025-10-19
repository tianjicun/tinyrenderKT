package com.github.tianjicun.tinyrenderer

import com.github.tianjicun.geometry.Matrix
import com.github.tianjicun.geometry.Vector
import com.github.tianjicun.geometry.matrixOf
import com.github.tianjicun.geometry.vectorOf
import com.github.tianjicun.renderer.IFragmentShader
import com.github.tianjicun.renderer.IModel
import com.github.tianjicun.renderer.IVertexShader
import com.github.tianjicun.renderer.Renderer
import com.github.tianjicun.tgaimage.TgaColor
import kotlin.math.max
import kotlin.math.pow

class PhongShader(
    private val model: IModel<TgaColor>,
    light: Vector,
    renderer: Renderer,
) : IVertexShader, IFragmentShader<TgaColor> {
    private val modelView: Matrix = renderer.modelView
    private val perspective: Matrix = renderer.perspective
    private val triangle: MutableList<Vector> = mutableListOf()
    private val varyingUv: MutableList<Vector> = mutableListOf()
    private val varyingNorm: MutableList<Vector> = mutableListOf()

    private val l: Vector = (modelView * vectorOf(light.x, light.y, light.z, 0.0)).normalized().also {
        logger.d("Normalized light direction: $it")
    }

    /**
     * For logging and debugging purposes.
     */
    private var facetId: Int = 0

    override fun vertex(faceId: Int, vertexId: Int): Vector {
        facetId = faceId
        if (vertexId == 0) {
            varyingNorm.clear()
            varyingUv.clear()
            triangle.clear()
        }
        varyingUv += model.uv(faceId, vertexId)
        // See normal vector transformation caveat: https://haqr.eu/tinyrenderer/textures/#homework-1-smooth-shading
        varyingNorm += modelView.invertTranspose() * model.normal(faceId, vertexId)
        val glPosition = modelView * model.vertex(faceId, vertexId)
        triangle += glPosition
        return perspective * glPosition
    }

    override fun fragment(bar: Vector): TgaColor? {
        val E = matrixOf(
            triangle[1] - triangle[0],
            triangle[2] - triangle[0],
        )
        val U = matrixOf(
            varyingUv[1] - varyingUv[0],
            varyingUv[2] - varyingUv[0],
        )
        if (U.det() == 0.0) {
            logger.w("Ignoring fragment due to U-matrix being not invertible, faceId=$facetId")
            return null
        }
        val T = U.invert() * E
        val D = matrixOf(
            T[0].normalized(),  // tangent vector
            T[1].normalized(),          // bi-tangent vector
            (varyingNorm[0] * bar.x + varyingNorm[1] * bar.y + varyingNorm[2] * bar.z).normalized(),   // interpolated norm
            vectorOf(0, 0, 0, 1),   // Darboux frame
        )

        val uv = varyingUv[0] * bar.x + varyingUv[1] * bar.y + varyingUv[2] * bar.z
        val n = (D.transpose() * model.normal(uv)).normalized()
        val r = (n * (n * l) * 2.0 - l).normalized()
        val ambient = 0.4
        val diffuse = max(n * l, 0.0)
        val spec = model.specularMap?.sample2d(uv)?.gray?.toDouble()?.let { it / 255.0 } ?: 0.0
        // cos(r, v) = r.z
        val specular = max(r.z, 0.0).pow(35) * (0.5 + 2.0 * spec)
        val color = model.diffuseMap?.sample2d(uv)?.apply {
            forEachChannel { ch, oldValue ->
                this[ch] = (oldValue * (ambient + diffuse + specular)).toInt().coerceAtMost(255)
            }
        }
        return color
    }
}