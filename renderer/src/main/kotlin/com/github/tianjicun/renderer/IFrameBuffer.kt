package com.github.tianjicun.renderer

interface IFrameBuffer<ColorType> {
    val width: Int

    val height: Int

    fun setColor(x: Int, y: Int, color: ColorType)
}