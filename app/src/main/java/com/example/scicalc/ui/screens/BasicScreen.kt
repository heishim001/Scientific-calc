package com.example.scicalc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.CalculatorViewModel
import com.example.scicalc.HistoryEntry
import com.example.scicalc.ui.components.CalcDisplay
import com.example.scicalc.ui.components.CalcKey
import com.example.scicalc.ui.components.KeyStyle
import com.example.scicalc.ui.theme.SurfacePanel
import com.example.scicalc.ui.theme.TextSecondary

@Composable
fun BasicScreen(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CalcDisplay(
            expression = viewModel.expression,
            result = viewModel.resultText,
            error = viewModel.errorText,
            modifier = Modifier.padding(top = 8.dp)
        )

        // reading historyVersion ensures this section recomposes when history changes
        val historyTick = viewModel.historyVersion
        if (viewModel.history.isNotEmpty()) {
            Text(
                text = "History",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.history.take(10)) { entry ->
                    HistoryChip(entry = entry, onClick = { viewModel.useHistoryResult(entry) })
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        val rows = listOf(
            listOf("C" to KeyStyle.FUNCTION, "(" to KeyStyle.FUNCTION, ")" to KeyStyle.FUNCTION, "⌫" to KeyStyle.FUNCTION),
            listOf("7" to KeyStyle.NUMBER, "8" to KeyStyle.NUMBER, "9" to KeyStyle.NUMBER, "÷" to KeyStyle.OPERATOR),
            listOf("4" to KeyStyle.NUMBER, "5" to KeyStyle.NUMBER, "6" to KeyStyle.NUMBER, "×" to KeyStyle.OPERATOR),
            listOf("1" to KeyStyle.NUMBER, "2" to KeyStyle.NUMBER, "3" to KeyStyle.NUMBER, "-" to KeyStyle.OPERATOR),
            listOf("0" to KeyStyle.NUMBER, "." to KeyStyle.NUMBER, "%" to KeyStyle.OPERATOR, "+" to KeyStyle.OPERATOR),
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { (label, style) ->
                    CalcKey(
                        label = label,
                        style = style,
                        modifier = Modifier.weight(1f)
                    ) {
                        handleBasicKey(viewModel, label)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CalcKey(label = "=", style = KeyStyle.EQUALS, modifier = Modifier.fillMaxWidth()) {
                viewModel.evaluate()
            }
        }
    }
}

@Composable
private fun HistoryChip(entry: HistoryEntry, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfacePanel)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = "${entry.expression} = ${entry.result}",
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}

private fun handleBasicKey(viewModel: CalculatorViewModel, label: String) {
    when (label) {
        "C" -> viewModel.clearAll()
        "⌫" -> viewModel.backspace()
        else -> viewModel.append(label)
    }
}
