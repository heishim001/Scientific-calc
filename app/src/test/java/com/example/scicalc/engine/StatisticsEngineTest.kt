package com.example.scicalc.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StatisticsEngineTest {

    @Test
    fun basicStats() {
        val r = StatisticsEngine.compute(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))
        assertEquals(8, r.count)
        assertEquals(40.0, r.sum, 1e-9)
        assertEquals(5.0, r.mean, 1e-9)
        assertEquals(4.5, r.median, 1e-9)
        assertEquals(listOf(4.0), r.mode)
        assertEquals(2.0, r.populationStdDev, 1e-9)
    }

    @Test
    fun medianOfOddCount() {
        val r = StatisticsEngine.compute(listOf(1.0, 3.0, 2.0))
        assertEquals(2.0, r.median, 1e-9)
    }

    @Test
    fun noModeWhenAllUnique() {
        val r = StatisticsEngine.compute(listOf(1.0, 2.0, 3.0, 4.0))
        assertEquals(emptyList<Double>(), r.mode)
    }

    @Test
    fun emptyListThrows() {
        assertThrows(StatsException::class.java) {
            StatisticsEngine.compute(emptyList())
        }
    }

    @Test
    fun singleValueHasZeroVarianceAndStdDev() {
        val r = StatisticsEngine.compute(listOf(7.0))
        assertEquals(0.0, r.populationStdDev, 1e-9)
        assertEquals(0.0, r.variance, 1e-9) // sample variance undefined for n=1, defined as 0 here
    }
}
