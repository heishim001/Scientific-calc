package com.example.scicalc

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.scicalc.engine.AngleMode
import com.example.scicalc.engine.ExpressionEngine
import com.example.scicalc.engine.Matrix
import com.example.scicalc.engine.MatrixException
import com.example.scicalc.engine.StatisticsEngine
import com.example.scicalc.engine.StatsException

enum class CalcMode { BASIC, SCIENTIFIC, MATRIX, STATS }

data class HistoryEntry(val expression: String, val result: String)

class CalculatorViewModel : ViewModel() {

    var mode by mutableStateOf(CalcMode.BASIC)

    // ---- Basic / Scientific shared state ----
    var expression by mutableStateOf("")
    var resultText by mutableStateOf("")
    var errorText by mutableStateOf<String?>(null)
    var angleMode by mutableStateOf(AngleMode.DEGREES)
    val history = mutableListOf<HistoryEntry>()
    var historyVersion by mutableStateOf(0) // bump to trigger recomposition on history list mutation

    fun onAngleModeToggle() {
        angleMode = if (angleMode == AngleMode.DEGREES) AngleMode.RADIANS else AngleMode.DEGREES
        ExpressionEngine.angleMode = angleMode
    }

    fun append(token: String) {
        errorText = null
        expression += token
    }

    fun backspace() {
        errorText = null
        if (expression.isNotEmpty()) expression = expression.dropLast(1)
    }

    fun clearAll() {
        expression = ""
        resultText = ""
        errorText = null
    }

    fun evaluate() {
        if (expression.isBlank()) return
        ExpressionEngine.angleMode = angleMode
        try {
            val value = ExpressionEngine.evaluate(expression)
            val formatted = formatNumber(value)
            resultText = formatted
            errorText = null
            history.add(0, HistoryEntry(expression, formatted))
            historyVersion++
        } catch (e: Exception) {
            errorText = e.message ?: "Error"
            resultText = ""
        }
    }

    fun useHistoryResult(entry: HistoryEntry) {
        expression = entry.result
        resultText = ""
        errorText = null
    }

    private fun formatNumber(value: Double): String {
        if (value == value.toLong().toDouble() && kotlin.math.abs(value) < 1e15) {
            return value.toLong().toString()
        }
        val s = "%.10f".format(value).trimEnd('0').trimEnd('.')
        return s
    }

    // ---- Matrix mode state ----
    var matrixSize by mutableStateOf(2)
    var matrixAData = mutableStateOf(emptyGrid(2))
    var matrixBData = mutableStateOf(emptyGrid(2))
    var matrixResultText by mutableStateOf("")
    var matrixErrorText by mutableStateOf<String?>(null)

    private fun emptyGrid(size: Int) = Array(size) { Array(size) { "" } }

    fun setMatrixSize(size: Int) {
        matrixSize = size
        matrixAData.value = emptyGrid(size)
        matrixBData.value = emptyGrid(size)
        matrixResultText = ""
        matrixErrorText = null
    }

    fun updateMatrixCell(which: Char, r: Int, c: Int, value: String) {
        val source = if (which == 'A') matrixAData.value else matrixBData.value
        // Build a new outer array (with the same row arrays) so Compose's State
        // detects the identity change, then mutate the target cell.
        val updated = source.copyOf()
        updated[r] = updated[r].copyOf()
        updated[r][c] = value
        if (which == 'A') matrixAData.value = updated else matrixBData.value = updated
    }

    private fun gridToMatrix(grid: Array<Array<String>>): Matrix {
        val rows = grid.map { row -> row.map { it.toDoubleOrNull() ?: 0.0 } }
        return Matrix.fromRows(rows)
    }

    fun computeMatrixOp(op: String) {
        matrixErrorText = null
        try {
            val a = gridToMatrix(matrixAData.value)
            val b = gridToMatrix(matrixBData.value)
            val result: Matrix = when (op) {
                "A+B" -> a.add(b)
                "A-B" -> a.subtract(b)
                "A×B" -> a.multiply(b)
                "Aᵗ" -> a.transpose()
                "Bᵗ" -> b.transpose()
                "A⁻¹" -> a.inverse()
                "B⁻¹" -> b.inverse()
                else -> throw MatrixException("Unknown operation")
            }
            matrixResultText = result.formatted()
        } catch (e: MatrixException) {
            matrixErrorText = e.message
            matrixResultText = ""
        } catch (e: Exception) {
            matrixErrorText = "Invalid matrix input"
            matrixResultText = ""
        }
    }

    fun computeMatrixDeterminant(which: Char) {
        matrixErrorText = null
        try {
            val m = gridToMatrix(if (which == 'A') matrixAData.value else matrixBData.value)
            val det = m.determinant()
            matrixResultText = "det($which) = ${formatNumber(det)}"
        } catch (e: MatrixException) {
            matrixErrorText = e.message
            matrixResultText = ""
        }
    }

    // ---- Statistics mode state ----
    var statsInput by mutableStateOf("")
    var statsResultText by mutableStateOf("")
    var statsErrorText by mutableStateOf<String?>(null)

    fun computeStats() {
        statsErrorText = null
        try {
            val values = statsInput.split(",", " ", "\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { it.toDouble() }
            val r = StatisticsEngine.compute(values)
            statsResultText = buildString {
                appendLine("n = ${r.count}")
                appendLine("Sum = ${formatNumber(r.sum)}")
                appendLine("Mean = ${formatNumber(r.mean)}")
                appendLine("Median = ${formatNumber(r.median)}")
                appendLine(
                    "Mode = " + if (r.mode.isEmpty()) "none" else r.mode.joinToString(", ") { formatNumber(it) }
                )
                appendLine("Range = ${formatNumber(r.range)}")
                appendLine("Sample Variance = ${formatNumber(r.variance)}")
                appendLine("Sample Std Dev = ${formatNumber(r.stdDev)}")
                appendLine("Population Variance = ${formatNumber(r.populationVariance)}")
                append("Population Std Dev = ${formatNumber(r.populationStdDev)}")
            }
        } catch (e: StatsException) {
            statsErrorText = e.message
            statsResultText = ""
        } catch (e: NumberFormatException) {
            statsErrorText = "Use numbers separated by commas or spaces"
            statsResultText = ""
        }
    }
}
