package com.example.scicalc.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MatrixTest {

    private val a = Matrix.fromRows(listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))
    private val b = Matrix.fromRows(listOf(listOf(5.0, 6.0), listOf(7.0, 8.0)))

    @Test
    fun addition() {
        val result = a.add(b)
        assertEquals(6.0, result[0, 0], 1e-9)
        assertEquals(8.0, result[0, 1], 1e-9)
        assertEquals(10.0, result[1, 0], 1e-9)
        assertEquals(12.0, result[1, 1], 1e-9)
    }

    @Test
    fun multiplication() {
        val result = a.multiply(b)
        assertEquals(19.0, result[0, 0], 1e-9)
        assertEquals(22.0, result[0, 1], 1e-9)
        assertEquals(43.0, result[1, 0], 1e-9)
        assertEquals(50.0, result[1, 1], 1e-9)
    }

    @Test
    fun determinant2x2() {
        assertEquals(-2.0, a.determinant(), 1e-9)
    }

    @Test
    fun determinant3x3() {
        val m = Matrix.fromRows(
            listOf(
                listOf(6.0, 1.0, 1.0),
                listOf(4.0, -2.0, 5.0),
                listOf(2.0, 8.0, 7.0)
            )
        )
        assertEquals(-306.0, m.determinant(), 1e-9)
    }

    @Test
    fun inverseTimesOriginalIsIdentity() {
        val inv = a.inverse()
        val product = a.multiply(inv)
        assertEquals(1.0, product[0, 0], 1e-9)
        assertEquals(0.0, product[0, 1], 1e-9)
        assertEquals(0.0, product[1, 0], 1e-9)
        assertEquals(1.0, product[1, 1], 1e-9)
    }

    @Test
    fun singularMatrixThrowsOnInverse() {
        val singular = Matrix.fromRows(listOf(listOf(1.0, 2.0), listOf(2.0, 4.0)))
        assertThrows(MatrixException::class.java) {
            singular.inverse()
        }
    }

    @Test
    fun transpose() {
        val t = a.transpose()
        assertEquals(1.0, t[0, 0], 1e-9)
        assertEquals(3.0, t[0, 1], 1e-9)
        assertEquals(2.0, t[1, 0], 1e-9)
        assertEquals(4.0, t[1, 1], 1e-9)
    }

    @Test
    fun mismatchedDimensionsThrowOnAdd() {
        val threeByThree = Matrix(3, 3)
        assertThrows(MatrixException::class.java) {
            a.add(threeByThree)
        }
    }
}
