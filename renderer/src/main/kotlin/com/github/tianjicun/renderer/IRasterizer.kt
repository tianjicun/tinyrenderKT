package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.Vector

interface IRasterizer {
    /**
     * @param vertices ModelViewPerspective transformed vertices from VertexShader in homogeneous coordinates
     */
    fun <ColorType> rasterize(
        vertices: Array<Vector>,
        fragmentShader: IFragmentShader<ColorType>,
        frameBuffer: IFrameBuffer<ColorType>
    )
}