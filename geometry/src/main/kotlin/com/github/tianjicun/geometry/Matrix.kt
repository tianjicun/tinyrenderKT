package com.github.tianjicun.geometry

class Matrix(val row: Int, val column: Int) {

    internal val data = DoubleArray(row * column)

    constructor(row: Int, column: Int, init: (Int, Int) -> Double) : this(row, column) {
        for (i in 0 until row * column) data[i] = init(i / column, i % column)
    }

    operator fun get(r: Int): Vector {
        return Vector(data.sliceArray(r * column until (r + 1) * column))
    }

    operator fun get(r: Int, c: Int): Double = data[r * column + c]

    operator fun plus(other: Matrix): Matrix {
        check(row == other.row && column == other.column) {
            "Can't add matrix of different sizes"
        }
        return Matrix(row, column) { r, c -> this[r][c] * other[r][c] }
    }

    operator fun unaryPlus() = this

    operator fun unaryMinus(): Matrix {
        return Matrix(row, column) { r, c -> -this[r][c] }
    }

    operator fun minus(other: Matrix): Matrix {
        check(row == other.row && column == other.column) {
            "Can't add matrix of different sizes"
        }
        return Matrix(row, column) { r, c -> this[r][c] - other[r][c] }
    }

    operator fun <T : Number> times(scalar: T): Matrix {
        return Matrix(row, column) { r, c -> this[r][c] * scalar.toDouble() }
    }

    operator fun times(vector: Vector): Vector {
        check(column == vector.size) {
            "Incompatible sizes, this.column = $column, vector.size = ${vector.size}"
        }
        return Vector(row) { i -> this[i] * vector }
    }

    operator fun times(other: Matrix): Matrix {
        check(column == other.row) {
            "Incompatible sizes, this.column = $column, other.row = ${other.row}"
        }
        return Matrix(row, other.column) { r, c ->
            var ret = 0.0
            for (i in 0 until column) {
                ret += this[r][i] * other[i][c]
            }
            ret
        }
    }

    operator fun <T : Number> div(scalar: T): Matrix {
        val d = scalar.toDouble()
        check(d != 0.0) {
            "Dividing by zero!"
        }
        return this * (1.0 / d)
    }

    fun transpose(): Matrix {
        return Matrix(column, row) { r, c -> this[c][r] }
    }

    fun cofactor(r: Int, c: Int): Double {
        check(row == column) {
            "Cofactor is not applicable for non square matrices"
        }
        val submatrix = Matrix(row - 1, column - 1) { rr, cc ->
            val i = if (rr < r) rr else (rr + 1)
            val j = if (cc < c) cc else (cc + 1)
            this[i][j]
        }
        return if ((r + c) % 2 == 0) submatrix.det() else -submatrix.det()
    }

    fun adjugateTranspose(): Matrix {
        check(row == column) {
            "Adjugate transpose is not applicable for non square matrices"
        }
        return Matrix(row, column) { r, c -> cofactor(r, c) }
    }

    fun det(): Double {
        check(row == column) {
            "Cofactor is not applicable for non square matrices"
        }
        if (row == 1) return data[0]
        var ret = 0.0
        for (i in 0 until column) ret += data[i] * cofactor(0, i)
        return ret
    }

    fun invertTranspose(): Matrix {
        check(row == column) {
            "Inversion is not applicable for non square matrices"
        }
        val adjugate = adjugateTranspose()
        return adjugate / (adjugate[0] * this[0])
    }

    fun invert(): Matrix {
        return invertTranspose().transpose()
    }

    override fun hashCode(): Int {
        // TODO include row and column in hash
        return data.contentHashCode()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Matrix || other.row != row || other.column != column) return false
        for (i in 0 until row) {
            for (j in 0 until column) {
                if (this[i][j] != other[i][j]) return false
            }
        }
        return true
    }

    override fun toString(): String {
        return mutableListOf<Vector>().apply {
            for (i in 0 until row) add(this[i])
        }.joinToString("\n")
    }
}

fun matrixOf(vararg rows: Vector): Matrix {
    val row = rows.size
    val col = rows[0].size
    return Matrix(row, col) { r, c -> rows[r][c] }
}

operator fun Double.times(matrix: Matrix): Matrix {
    return matrix * this
}

operator fun Vector.times(matrix: Matrix): Vector {
    check(size == matrix.row) {
        "Size doesn't match row = ${matrix.row}, size = $size"
    }
    return Vector(matrix.column) { i ->
        var ret = 0.0
        for (j in 0 until matrix.row) {
            ret += this[j] * matrix[j][i]
        }
        ret
    }
}

fun Vector.toMatrix(): Matrix = matrixOf(this)

fun Matrix.toVector(): Vector {
    check(row == 1 || column == 1) {
        "Either row or column or both must be 1 to convert to vector"
    }
    return Vector(data)
}

fun Vector.cross(other: Vector): Vector {
    check(size == other.size && size == 3) {
        "Cross product is only applicable for 3-dimensional vector: size = $size, other.size = ${other.size}"
    }
    val mat = matrixOf(
        Vector(DoubleArray(size)), this, other
    )
    return vectorOf(
        mat.cofactor(0, 0),
        mat.cofactor(0, 1),
        mat.cofactor(0, 2),
    )
}