package com.github.tianjicun.geometry

import kotlin.math.sqrt

class Vector(val size: Int) {

    internal val data: DoubleArray = DoubleArray(size)

    val x: Double by lazy { data[0] }
    val y: Double by lazy { data[1] }
    val z: Double by lazy { data[2] }
    val w: Double by lazy { data[3] }
    val xy: Vector by lazy { vectorOf(data[0], data[1]) }
    val xyz: Vector by lazy { vectorOf(data[0], data[1], data[2]) }

    constructor(size: Int, init: (Int) -> Double) : this(size) {
        data.forEachIndexed { index, _ ->
            data[index] = init(index)
        }
    }

    constructor(arr: DoubleArray) : this(arr.size) {
        data.forEachIndexed { index, _ ->
            data[index] = arr[index]
        }
    }

    override fun hashCode(): Int {
        return data.contentHashCode()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Vector || size != other.size) return false
        for (i in 0 until size) if (data[i] != other[i]) return false
        return true
    }

    override fun toString(): String {
        return data.contentToString()
    }

    fun normalized(): Vector {
        val norm = norm()
        return this / norm
    }

    operator fun get(index: Int): Double {
        return data[index]
    }

    operator fun get(firstIndex: Int = 0, lastIndex: Int): Vector {
        return Vector(lastIndex - firstIndex + 1) { i -> data[i + firstIndex] }
    }

    operator fun plus(other: Vector): Vector {
        check(size == other.size) {
            "Can't add vectors of size $size and ${other.size}"
        }
        return Vector(size) { i -> data[i] + other[i] }
    }

    operator fun unaryPlus(): Vector = this

    operator fun unaryMinus(): Vector {
        return Vector(size) { i -> -data[i] }
    }

    operator fun minus(other: Vector): Vector {
        return -other + this
    }

    operator fun <T : Number> times(value: T): Vector {
        return Vector(size) { i ->
            data[i] * value.toDouble()
        }
    }

    operator fun times(other: Vector): Double {
        check(size == other.size) {
            "Can't dot product vector of size $size and ${other.size}"
        }
        var ret = 0.0
        for (i in 0 until size) ret += data[i] * other[i]
        return ret
    }

    operator fun <T : Number> div(value: T): Vector {
        val d = value.toDouble()
        check(d != 0.0) {
            "Can't divide by 0.0"
        }
        return this * (1.0 / d)
    }
}

fun Vector.norm(): Double {
    return sqrt(this * this)
}

fun <T : Number> Vector.map(mapper: (Double) -> T): Vector {
    return Vector(size) { i ->
        mapper(this[i]).toDouble()
    }
}

fun <T : Number> vectorOf(vararg vec: T): Vector {
    return Vector(vec.size) { i -> vec[i].toDouble() }
}

fun <T : Number> vectorOf(list: List<T>): Vector {
    return Vector(list.size) { i -> list[i].toDouble() }
}

operator fun <T : Number> T.times(vec: Vector): Vector {
    return vec * toDouble()
}