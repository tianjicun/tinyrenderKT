package com.github.tianjicun.renderer

import com.github.tianjicun.geometry.Vector

interface IModel<ColorType> {
    val facets: Int

    val diffuseMap: ITexture<ColorType>?

    val specularMap: ITexture<ColorType>?

    val normalMap: ITexture<ColorType>?

    fun vertex(faceId: Int, vertexId: Int): Vector

    fun uv(faceId: Int, vertexId: Int): Vector

    /**
     * Get vertex normal (defined in model space) from model data.
     */
    fun normal(faceId: Int, vertexId: Int): Vector

    /**
     * Sample from normal map (defined in model or tangent space depending on implementation).
     * @param uv position to sample in uv coordinates
     */
    fun normal(uv: Vector): Vector
}