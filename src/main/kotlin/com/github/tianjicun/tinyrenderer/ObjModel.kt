package com.github.tianjicun.tinyrenderer

import com.github.tianjicun.geometry.Vector
import com.github.tianjicun.geometry.vectorOf
import com.github.tianjicun.renderer.IModel
import com.github.tianjicun.renderer.ITexture
import com.github.tianjicun.tgaimage.TgaColor
import com.github.tianjicun.tgaimage.readTgaFile
import java.io.File
import kotlin.system.measureTimeMillis
import kotlin.time.measureTimedValue

private const val DEBUG = false

class ObjModel(private val objFilename: String) : IModel<TgaColor> {
    private val vertices: MutableList<Vector> = mutableListOf()
    private val tex: MutableList<Vector> = mutableListOf()
    private val norm: MutableList<Vector> = mutableListOf()
    private val facetVertex: MutableList<Int> = mutableListOf()
    private val facetTex: MutableList<Int> = mutableListOf()
    private val facetNorm: MutableList<Int> = mutableListOf()

    init {
        measureTimeMillis {
            loadObjFile(objFilename)
        }.also {
            logger.d("Took ${it}ms")
        }
    }

    override val facets by lazy { facetVertex.size / 3 }

    override val diffuseMap: ITexture<TgaColor> by lazy {
        measureTimedValue {
            loadTexture("_diffuse.tga")
        }.let { (texture, duration) ->
            logger.d("Took $duration")
            texture
        }
    }

    override val specularMap: ITexture<TgaColor> by lazy {
        measureTimedValue {
            loadTexture("_spec.tga")
        }.let { (texture, duration) ->
            logger.d("Took $duration")
            texture
        }
    }

    override val normalMap: ITexture<TgaColor> by lazy {
        measureTimedValue {
            loadTexture("_nm_tangent.tga")
        }.let { (texture, duration) ->
            logger.d("Took $duration")
            texture
        }
    }

    override fun vertex(faceId: Int, vertexId: Int): Vector {
        return vertices[facetVertex[faceId * 3 + vertexId]]
    }

    override fun uv(faceId: Int, vertexId: Int): Vector {
        return tex[facetTex[faceId * 3 + vertexId]]
    }

    override fun normal(faceId: Int, vertexId: Int): Vector {
        return norm[facetNorm[faceId * 3 + vertexId]]
    }

    override fun normal(uv: Vector): Vector {
        val color = normalMap.sample2d(uv)
        return vectorOf(color.red, color.green, color.blue, 0) * 2.0 / 255.0 - vectorOf(1, 1, 1, 0)
    }

    private fun loadObjFile(filename: String) {
        logger.i("Loading obj file $filename")
        val file = File(filename)
        check(file.exists() && file.isFile) {
            "Obj file doesn't exist or invalid: $filename"
        }
        file.useLines { lines ->
            lines.forEach { line ->
                val tokens = line.split("\\s+".toRegex())
                if (tokens.isNotEmpty()) {
                    when (tokens[0]) {
                        "v" -> {
                            // v x y z
                            vertices += vectorOf(
                                tokens[1].toDouble(),
                                tokens[2].toDouble(),
                                tokens[3].toDouble(),
                                1.0,
                            )
                        }

                        "vt" -> {
                            // vt u v w
                            // tex += <u, 1-v>
                            tex += vectorOf(tokens[1].toDouble(), 1 - tokens[2].toDouble())
                        }

                        "vn" -> {
                            // vn x y z
                            // Careful when compositing homogeneous coordinates!
                            norm += vectorOf(tokens[1].toDouble(), tokens[2].toDouble(), tokens[3].toDouble(), 0)
                        }

                        "f" -> {
                            // f v1/vt1/vn1 v2/vt2/vn2 v3/vt3/vn3
                            for (i in 1..3) {
                                val vertex = tokens[i].split("/")
                                facetVertex += vertex[0].toInt() - 1
                                facetTex += vertex[1].toInt() - 1
                                facetNorm += vertex[2].toInt() - 1
                            }
                        }

                        "#" -> {
                            logger.i(line)
                        }

                        else -> {
                            if (line.trim().isNotEmpty()) logger.d("Line ignored: $line")
                        }
                    }
                }
            }
        }
    }

    private fun loadTexture(texName: String): ITexture<TgaColor> {
        val filename = objFilename.take(objFilename.lastIndexOf(".")) + texName
        logger.i("Loading texture $filename")
        val tex = TgaTexture(readTgaFile(filename))
        if (DEBUG) {
            tex.writeToFile("out//tex_${filename}")
        }
        return tex
    }
}