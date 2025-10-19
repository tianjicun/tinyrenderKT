package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.Vector

interface IVertexShader {
    fun vertex(faceId: Int, vertexId: Int): Vector
}