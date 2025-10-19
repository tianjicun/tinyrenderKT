package com.github.tianjicun.geometry.test

import com.github.tianjicun.geometry.matrixOf
import com.github.tianjicun.geometry.vectorOf
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class MatrixTest {
    val mat1 = matrixOf(
        vectorOf(-1.0, 0.0, 1.0),
        vectorOf(2.0, -2.0, 0.5),
    )

    @Test
    fun testEquals() {
        val mat2 = matrixOf(
            vectorOf(1.0, -0.0, -1.0),
            vectorOf(1.0, 0.0, -1.0),
        )
        assertNotEquals(mat1, mat2)
    }

    @Test
    fun testGetter() {
        assertEquals(vectorOf(2.0, -2.0, 0.5), mat1[1])
        assertEquals(1.0, mat1[0][2])
        assertThrows<Exception> {
            mat1[2][2]
        }
    }

    @Test
    fun testTranspose() {
        println(mat1)
        val mat2 = matrixOf(
            vectorOf(-1.0, 2.0),
            vectorOf(0.0, -2.0),
            vectorOf(1.0, 0.5),
        )
        println(mat2)
        assertEquals(mat1.transpose(), mat2)
    }

    @Test
    fun testDetAndCofactor() {
        assertThrows<Exception> {
            mat1.det()
        }
        assertThrows<Exception> {
            mat1.cofactor(0, 0)
        }
        val mat2 = matrixOf(
            vectorOf(1.0, 0.0, 1.1),
            vectorOf(1.0, 1.0, -1.1),
            vectorOf(-1.0, 2.0, 0.1),
        )
        println(mat2.det())
        val sub = matrixOf(
            vectorOf(1.0, -1.1),
            vectorOf(2.0, 0.1),
        )
        assertEquals(mat2.cofactor(0, 0), sub.det())
        val sub1 = matrixOf(
            vectorOf(1.0, -1.1),
            vectorOf(-1.0, 0.1),
        )
        println(mat2.cofactor(0, 1))
        assertEquals(mat2.cofactor(0, 1), -sub1.det())
    }

    @Test
    fun testPlusAndMinus() {
        val mat2 = matrixOf(
            vectorOf(1.0, 1.1),
            vectorOf(1.0, 1.1),
            vectorOf(-1.0, 0.1),
        )
        assertThrows<Exception> {
            mat1 + mat2
        }
        println(mat1 + mat2.transpose())
        assertEquals(mat1, +mat1)
        assertEquals(-mat2 + mat1.transpose(), mat1.transpose() - mat2)
    }

    @Test
    fun testMultiplyAndDivide() {}

    @Test
    fun testInversion() {
        assertThrows<Exception> {
            mat1.invert()
        }
        val mat = matrixOf(
            vectorOf(2.0, 1.0, -1.0),
            vectorOf(-2.0, 3.0, 1.0),
            vectorOf(0.0, 2.0, -2.0),
        )
        val i = matrixOf(
            vectorOf(1.0, 0.0, 0.0),
            vectorOf(0.0, 1.0, 0.0),
            vectorOf(0.0, 0.0, 1.0),
        )
        println(mat.invert())
        println(mat.invert() * mat)
        assertEquals(mat * mat.invert(), i)
    }
}