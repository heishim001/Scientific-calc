package com.example.scicalc.engine

import kotlin.math.sqrt

class StatsException(message: String) : Exception(message)

data class StatsResult(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val mode: List<Double>,
    val range: Double,
    val variance: Double,        // sample variance (n-1)
    val populationVariance: Double, // population variance (n)
    val stdDev: Double,          // sample std dev
    val populationStdDev: Double // population std dev
)

object StatisticsEngine {

    fun compute(values: List<Double>): StatsResult {
        if (values.isEmpty()) throw StatsException("Enter at least one number")
        val n = values.size
        val sum = values.sum()
        val mean = sum / n

        val sorted = values.sorted()
        val median = if (n % 2 == 0) {
            (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        } else {
            sorted[n / 2]
        }

        val freq = values.groupBy { it }.mapValues { it.value.size }
        val maxFreq = freq.values.maxOrNull() ?: 0
        val mode = if (maxFreq <= 1) emptyList() else freq.filterValues { it == maxFreq }.keys.sorted()

        val range = (sorted.lastOrNull() ?: 0.0) - (sorted.firstOrNull() ?: 0.0)

        val squaredDiffs = values.sumOf { (it - mean) * (it - mean) }
        val populationVariance = squaredDiffs / n
        val sampleVariance = if (n > 1) squaredDiffs / (n - 1) else 0.0
        val populationStdDev = sqrt(populationVariance)
        val sampleStdDev = sqrt(sampleVariance)

        return StatsResult(
            count = n,
            sum = sum,
            mean = mean,
            median = median,
            mode = mode,
            range = range,
            variance = sampleVariance,
            populationVariance = populationVariance,
            stdDev = sampleStdDev,
            populationStdDev = populationStdDev
        )
    }
}
