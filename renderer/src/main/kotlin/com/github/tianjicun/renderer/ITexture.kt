package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.Vector

interface ITexture<ColorType> {
    fun sample2d(uv: Vector): ColorType
}