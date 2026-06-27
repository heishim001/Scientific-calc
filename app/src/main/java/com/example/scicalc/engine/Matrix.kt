package com.example.scicalc.engine

class MatrixException(message: String) : Exception(message)

/**
 * Simple dense matrix backed by a 2D DoubleArray, supporting the operations
 * needed by the calculator's Matrix mode for sizes 2x2 through 4x4:
 * addition, subtraction, multiplication, transpose, determinant, and inverse.
 */
class Matrix(val rows: Int, val cols: Int) {
    val data: Array<DoubleArray> = Array(rows) { DoubleArray(cols) }

    operator fun get(r: Int, c: Int) = data[r][c]
    operator fun set(r: Int, c: Int, value: Double) { data[r][c] = value }

    fun copy(): Matrix {
        val m = Matrix(rows, cols)
        for (r in 0 until rows) for (c in 0 until cols) m[r, c] = this[r, c]
        return m
    }

    companion object {
        fun fromRows(rowsList: List<List<Double>>): Matrix {
            val rows = rowsList.size
            val cols = rowsList.firstOrNull()?.size ?: 0
            val m = Matrix(rows, cols)
            for (r in 0 until rows) for (c in 0 until cols) m[r, c] = rowsList[r][c]
            return m
        }

        fun identity(n: Int): Matrix {
            val m = Matrix(n, n)
            for (i in 0 until n) m[i, i] = 1.0
            return m
        }
    }

    fun add(other: Matrix): Matrix {
        if (rows != other.rows || cols != other.cols) throw MatrixException("Matrices must be the same size to add")
        val result = Matrix(rows, cols)
        for (r in 0 until rows) for (c in 0 until cols) result[r, c] = this[r, c] + other[r, c]
        return result
    }

    fun subtract(other: Matrix): Matrix {
        if (rows != other.rows || cols != other.cols) throw MatrixException("Matrices must be the same size to subtract")
        val result = Matrix(rows, cols)
        for (r in 0 until rows) for (c in 0 until cols) result[r, c] = this[r, c] - other[r, c]
        return result
    }

    fun multiply(other: Matrix): Matrix {
        if (cols != other.rows) throw MatrixException("Inner dimensions must match to multiply (A's cols must equal B's rows)")
        val result = Matrix(rows, other.cols)
        for (r in 0 until rows) {
            for (c in 0 until other.cols) {
                var sum = 0.0
                for (k in 0 until cols) sum += this[r, k] * other[k, c]
                result[r, c] = sum
            }
        }
        return result
    }

    fun scalarMultiply(scalar: Double): Matrix {
        val result = Matrix(rows, cols)
        for (r in 0 until rows) for (c in 0 until cols) result[r, c] = this[r, c] * scalar
        return result
    }

    fun transpose(): Matrix {
        val result = Matrix(cols, rows)
        for (r in 0 until rows) for (c in 0 until cols) result[c, r] = this[r, c]
        return result
    }

    fun determinant(): Double {
        if (rows != cols) throw MatrixException("Determinant requires a square matrix")
        return determinantRecursive(data, rows)
    }

    private fun determinantRecursive(m: Array<DoubleArray>, n: Int): Double {
        if (n == 1) return m[0][0]
        if (n == 2) return m[0][0] * m[1][1] - m[0][1] * m[1][0]
        var det = 0.0
        var sign = 1.0
        for (col in 0 until n) {
            val minor = minorMatrix(m, n, 0, col)
            det += sign * m[0][col] * determinantRecursive(minor, n - 1)
            sign *= -1.0
        }
        return det
    }

    private fun minorMatrix(m: Array<DoubleArray>, n: Int, skipRow: Int, skipCol: Int): Array<DoubleArray> {
        val result = Array(n - 1) { DoubleArray(n - 1) }
        var ri = 0
        for (r in 0 until n) {
            if (r == skipRow) continue
            var ci = 0
            for (c in 0 until n) {
                if (c == skipCol) continue
                result[ri][ci] = m[r][c]
                ci++
            }
            ri++
        }
        return result
    }

    fun inverse(): Matrix {
        if (rows != cols) throw MatrixException("Inverse requires a square matrix")
        val n = rows
        val det = determinant()
        if (Math.abs(det) < 1e-12) throw MatrixException("Matrix is singular (determinant = 0); no inverse exists")

        // Cofactor / adjugate method (fine for n <= 4)
        val cofactors = Matrix(n, n)
        for (r in 0 until n) {
            for (c in 0 until n) {
                val minor = minorMatrix(data, n, r, c)
                val minorDet = determinantRecursive(minor, n - 1)
                val sign = if ((r + c) % 2 == 0) 1.0 else -1.0
                cofactors[r, c] = sign * minorDet
            }
        }
        val adjugate = cofactors.transpose()
        return adjugate.scalarMultiply(1.0 / det)
    }

    fun formatted(decimals: Int = 4): String {
        val sb = StringBuilder()
        for (r in 0 until rows) {
            sb.append("[ ")
            for (c in 0 until cols) {
                val v = this[r, c]
                val rounded = Math.round(v * Math.pow(10.0, decimals.toDouble())) / Math.pow(10.0, decimals.toDouble())
                val text = if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
                sb.append(text)
                if (c != cols - 1) sb.append(", ")
            }
            sb.append(" ]")
            if (r != rows - 1) sb.append("\n")
        }
        return sb.toString()
    }
}
