package com.github.tianjicun.tinyrenderer

import com.github.tianjicun.geometry.vectorOf
import com.github.tianjicun.renderer.defaultRenderer
import com.github.tianjicun.tgaimage.Format
import com.github.tianjicun.tgaimage.TgaColor
import com.github.tianjicun.tgaimage.TgaImage
import kotlin.system.measureTimeMillis

fun main(args: Array<String>) {
    val width = 800
    val height = 800
    val light = vectorOf(1, 1, 1)
    val eye = vectorOf(-1, 0, 2)
    val center = vectorOf(0, 0, 0)
    val up = vectorOf(0, 1, 0)
    val frameBuffer = TgaFrameBuffer(
        TgaImage(
            width, height, Format.RGBA.bpp, TgaColor(177, 195, 209, 255)
        )
    )

    defaultRenderer {
        lookAt(eye, center, up)
        initViewport(width / 16, height / 16, width * 7 / 8, height * 7 / 8)
        initZBuffer(width, height)

        logger.i("Rendering started")
        measureTimeMillis {
            for (file in args) {
                measureTimeMillis {
                    val model = ObjModel(file)
                    val shader = PhongShader(model, light, this)
                    for (f in 0 until model.facets) {
                        drawTriangle(f, shader, shader, frameBuffer)
                    }
                }.also {
                    logger.i("Took ${it}ms loading and rendering $file")
                }
            }
        }.also {
            logger.i("Total rendering time: ${it}ms")
        }
    }

    frameBuffer.writeToFile("out//framebuffer.tga")
}