package com.github.tianjicun.tinyrenderer

import com.github.tianjicun.renderer.IFrameBuffer
import com.github.tianjicun.tgaimage.TgaColor
import com.github.tianjicun.tgaimage.TgaImage
import kotlin.reflect.KProperty

class TgaFrameBuffer(private val image: TgaImage) : IFrameBuffer<TgaColor> {
    override val width: Int by image
    override val height: Int by image

    override fun setColor(x: Int, y: Int, color: TgaColor) {
        image.setColor(x, y, color)
    }

    fun writeToFile(filename: String) {
        // TODO vFlip=true?
        image.writeToFile(filename, true)
    }
}

operator fun TgaImage.getValue(selfRef: Any?, property: KProperty<*>): Int {
    return when (property.name) {
        "width" -> width
        "height" -> height
        else -> bytesPerPixel
    }
}