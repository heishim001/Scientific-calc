package com.example.scicalc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.scicalc.ui.components.LabeledNumberField
import com.example.scicalc.ui.components.SectionLabel
import com.example.scicalc.ui.theme.AccentBlue
import com.example.scicalc.ui.theme.AccentOrange
import com.example.scicalc.ui.theme.ErrorRed
import com.example.scicalc.ui.theme.SurfacePanel
import com.example.scicalc.ui.theme.TextPrimary
import com.example.scicalc.ui.theme.TextSecondary

@Composable
fun MatrixScreen(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SizeSelector(viewModel)

        MatrixInputGrid(label = "Matrix A", which = 'A', viewModel = viewModel)
        MatrixInputGrid(label = "Matrix B", which = 'B', viewModel = viewModel)

        OperationButtons(viewModel)

        ResultPanel(viewModel)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SizeSelector(viewModel: CalculatorViewModel) {
    Column {
        SectionLabel("Matrix size")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2, 3, 4).forEach { size ->
                val selected = viewModel.matrixSize == size
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) AccentBlue else SurfacePanel)
                        .clickable { viewModel.setMatrixSize(size) }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${size}×${size}",
                        color = if (selected) Color.Black else TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MatrixInputGrid(label: String, which: Char, viewModel: CalculatorViewModel) {
    val size = viewModel.matrixSize
    val grid = if (which == 'A') viewModel.matrixAData.value else viewModel.matrixBData.value

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfacePanel)
            .padding(12.dp)
    ) {
        SectionLabel(label)
        for (r in 0 until size) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (c in 0 until size) {
                    LabeledNumberField(
                        value = grid[r][c],
                        onValueChange = { viewModel.updateMatrixCell(which, r, c, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun OperationButtons(viewModel: CalculatorViewModel) {
    Column {
        SectionLabel("Operations")
        val ops = listOf("A+B", "A-B", "A×B", "Aᵗ", "Bᵗ", "A⁻¹", "B⁻¹")
        FlowRowSimple(ops) { op -> viewModel.computeMatrixOp(op) }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OpChip("det(A)") { viewModel.computeMatrixDeterminant('A') }
            OpChip("det(B)") { viewModel.computeMatrixDeterminant('B') }
        }
    }
}

@Composable
private fun FlowRowSimple(items: List<String>, onClick: (String) -> Unit) {
    // Simple wrap-style layout using chunked rows since FlowRow requires extra dependency
    val chunks = items.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chunks.forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { item ->
                    OpChip(item) { onClick(item) }
                }
            }
        }
    }
}

@Composable
private fun OpChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AccentOrange)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(text = label, color = Color.Black, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
private fun ResultPanel(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfacePanel)
            .padding(16.dp)
    ) {
        SectionLabel("Result")
        if (viewModel.matrixErrorText != null) {
            Text(
                text = viewModel.matrixErrorText ?: "",
                color = ErrorRed,
                fontSize = 14.sp
            )
        } else {
            Text(
                text = viewModel.matrixResultText.ifEmpty { "—" },
                color = TextPrimary,
                fontSize = 16.sp,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
            )
        }
    }
}
