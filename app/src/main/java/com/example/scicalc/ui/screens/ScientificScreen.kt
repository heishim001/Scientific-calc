package com.example.scicalc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.CalculatorViewModel
import com.example.scicalc.engine.AngleMode
import com.example.scicalc.ui.components.CalcDisplay
import com.example.scicalc.ui.components.CalcKey
import com.example.scicalc.ui.components.KeyStyle
import com.example.scicalc.ui.theme.AccentGreen
import com.example.scicalc.ui.theme.SurfaceKeyAlt
import com.example.scicalc.ui.theme.TextPrimary

@Composable
fun ScientificScreen(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CalcDisplay(
            expression = viewModel.expression,
            result = viewModel.resultText,
            error = viewModel.errorText,
            modifier = Modifier.padding(top = 8.dp)
        )

        AngleModeToggle(viewModel)

        Spacer(modifier = Modifier.weight(1f))

        // Scientific function rows
        val sciRows = listOf(
            listOf("sin(", "cos(", "tan(", "π"),
            listOf("asin(", "acos(", "atan(", "e"),
            listOf("sinh(", "cosh(", "tanh(", "n!"),
            listOf("log(", "ln(", "√(", "^"),
            listOf("nPr", "nCr", "(", ")")
        )
        sciRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { label ->
                    CalcKey(
                        label = displayLabel(label),
                        style = KeyStyle.FUNCTION,
                        modifier = Modifier.weight(1f)
                    ) {
                        handleSciFunctionKey(viewModel, label)
                    }
                }
            }
        }

        // Basic digits + operators (compact)
        val rows = listOf(
            listOf("C" to KeyStyle.FUNCTION, "⌫" to KeyStyle.FUNCTION, "%" to KeyStyle.OPERATOR, "÷" to KeyStyle.OPERATOR),
            listOf("7" to KeyStyle.NUMBER, "8" to KeyStyle.NUMBER, "9" to KeyStyle.NUMBER, "×" to KeyStyle.OPERATOR),
            listOf("4" to KeyStyle.NUMBER, "5" to KeyStyle.NUMBER, "6" to KeyStyle.NUMBER, "-" to KeyStyle.OPERATOR),
            listOf("1" to KeyStyle.NUMBER, "2" to KeyStyle.NUMBER, "3" to KeyStyle.NUMBER, "+" to KeyStyle.OPERATOR),
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { (label, style) ->
                    CalcKey(label = label, style = style, modifier = Modifier.weight(1f)) {
                        handleBasicLikeKey(viewModel, label)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcKey(label = "0", style = KeyStyle.NUMBER, modifier = Modifier.weight(1f)) {
                viewModel.append("0")
            }
            CalcKey(label = ".", style = KeyStyle.NUMBER, modifier = Modifier.weight(1f)) {
                viewModel.append(".")
            }
            CalcKey(label = "=", style = KeyStyle.EQUALS, modifier = Modifier.weight(2f)) {
                viewModel.evaluate()
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun displayLabel(raw: String): String = when (raw) {
    "sin(" -> "sin"
    "cos(" -> "cos"
    "tan(" -> "tan"
    "asin(" -> "sin⁻¹"
    "acos(" -> "cos⁻¹"
    "atan(" -> "tan⁻¹"
    "sinh(" -> "sinh"
    "cosh(" -> "cosh"
    "tanh(" -> "tanh"
    "log(" -> "log"
    "ln(" -> "ln"
    "√(" -> "√"
    else -> raw
}

private fun handleSciFunctionKey(viewModel: CalculatorViewModel, label: String) {
    when (label) {
        "n!" -> viewModel.append("!")
        "nPr", "nCr" -> viewModel.append(label.first().lowercase() + label.drop(1))
        else -> viewModel.append(label)
    }
}

private fun handleBasicLikeKey(viewModel: CalculatorViewModel, label: String) {
    when (label) {
        "C" -> viewModel.clearAll()
        "⌫" -> viewModel.backspace()
        else -> viewModel.append(label)
    }
}

@Composable
private fun AngleModeToggle(viewModel: CalculatorViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Angle mode:",
            color = TextPrimary,
            fontSize = 12.sp,
            modifier = Modifier.padding(end = 8.dp)
        )
        listOf(AngleMode.DEGREES to "DEG", AngleMode.RADIANS to "RAD").forEach { (m, label) ->
            val selected = viewModel.angleMode == m
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) AccentGreen else SurfaceKeyAlt)
                    .clickable {
                        if (viewModel.angleMode != m) viewModel.onAngleModeToggle()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = label,
                    color = if (selected) Color.Black else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}
