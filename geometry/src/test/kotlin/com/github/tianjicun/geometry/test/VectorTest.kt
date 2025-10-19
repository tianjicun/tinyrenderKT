package com.github.tianjicun.geometry.test

import com.github.tianjicun.geometry.Vector
import com.github.tianjicun.geometry.cross
import com.github.tianjicun.geometry.times
import com.github.tianjicun.geometry.vectorOf
import org.junit.jupiter.api.assertThrows
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class VectorTest() {
    val data3 = doubleArrayOf(1.0, 2.0, 0.0)
    val data4 = doubleArrayOf(1.0, 2.0, 0.0, -1.0)

    @Test
    fun testVectorCreation() {
        val v1 = vectorOf(1.0, 2.0, 0.0)
        assertEquals(v1.toString(), data3.contentToString())
        val v2 = Vector(data3)
        assertEquals(v2, v1)
        assertNotEquals(v1, vectorOf(1.0, 0.0, 1.0))
    }

    @Test
    fun testSize() {
        val v1 = Vector(data3)
        val v2 = Vector(data4)
        assertThrows<Exception> {
            v1 + v2
        }
        assertThrows<Exception> {
            v1 - v2
        }
    }

    @Test
    fun testPlusAndSubtract() {
        val v1 = Vector(data3)
        assertEquals(v1, +v1)
        val v2 = vectorOf(-1.0, 1.0, 0.2)
        assertEquals(v1 + v2, vectorOf(0.0, 3.0, 0.2))
        assertEquals(-v2, vectorOf(0.0, 0.0, 0.0) - v2)
    }

    @Test
    fun testMultiplyAndDivide() {
        val v1 = Vector(data3)
        assertEquals(v1, 1.0 * v1)
        assertEquals(v1, v1 * 1.0)
        assertEquals(v1 * 2.0, vectorOf(2.0, 4.0, 0.0))
        assertEquals(v1 / 2.0, vectorOf(0.5, 1.0, 0.0))
        assertThrows<Exception> {
            v1 / 0.0
        }
    }

    @Test
    fun testSubVector() {
        val v1 = Vector(data4)
        assertEquals(v1[0, 2], Vector(data3))
    }

    @Test
    fun testNormalized() {
        val v1 = Vector(data4)
        val normal = sqrt(6.0)
        assertEquals(v1.normalized(), vectorOf(
            data4[0] / normal,
            data4[1] / normal,
            data4[2] / normal,
            data4[3] / normal,
        ))
    }

    @Test
    fun testCrossProduct() {
        val v1 = Vector(data3)
        val v2 = vectorOf(-1.0, 0.0, 2.5)
        val v3 = Vector(data4)
        assertThrows<Exception> {
            v1.cross(v3)
        }
        println(v1.cross(v2))
        assertEquals(
            vectorOf(0.0, 0.0, 1.0),
            vectorOf(1.0, 0.0, 0.0).cross(vectorOf(0.0, 1.0, 0.0))
        )
    }
}