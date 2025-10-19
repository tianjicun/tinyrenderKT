package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.Vector

interface IFragmentShader<ColorType> {
    fun fragment(bar: Vector): ColorType?
}