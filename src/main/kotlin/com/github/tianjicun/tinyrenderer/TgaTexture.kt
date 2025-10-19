package com.github.tianjicun.tinyrenderer

import com.github.tianjicun.geometry.Vector
import com.github.tianjicun.renderer.ITexture
import com.github.tianjicun.tgaimage.TgaColor
import com.github.tianjicun.tgaimage.TgaImage

class TgaTexture(private val image: TgaImage) : ITexture<TgaColor> {
    override fun sample2d(uv: Vector): TgaColor {
        check(uv.x < 1.0 && uv.y < 1.0) {
            "uv must be in [0, 1)"
        }
        return image.getColor(
            (uv.x * image.width).toInt(), (uv.y * image.height).toInt()
        )
    }

    fun writeToFile(filename: String) {
        image.writeToFile(filename)
    }
}