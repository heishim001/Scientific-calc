package com.example.scicalc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.CalcMode
import com.example.scicalc.CalculatorViewModel
import com.example.scicalc.ui.screens.BasicScreen
import com.example.scicalc.ui.screens.MatrixScreen
import com.example.scicalc.ui.screens.ScientificScreen
import com.example.scicalc.ui.screens.StatsScreen
import com.example.scicalc.ui.theme.AccentOrange
import com.example.scicalc.ui.theme.Background
import com.example.scicalc.ui.theme.SurfacePanel
import com.example.scicalc.ui.theme.TextPrimary
import com.example.scicalc.ui.theme.TextSecondary

@Composable
fun CalculatorApp(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Text(
            text = "SciCalc",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp)
        )

        ModeTabs(
            selected = viewModel.mode,
            onSelect = { viewModel.mode = it }
        )

        Box(modifier = Modifier.weight(1f)) {
            when (viewModel.mode) {
                CalcMode.BASIC -> BasicScreen(viewModel)
                CalcMode.SCIENTIFIC -> ScientificScreen(viewModel)
                CalcMode.MATRIX -> MatrixScreen(viewModel)
                CalcMode.STATS -> StatsScreen(viewModel)
            }
        }
    }
}

@Composable
private fun ModeTabs(selected: CalcMode, onSelect: (CalcMode) -> Unit) {
    val tabs = listOf(
        CalcMode.BASIC to "Basic",
        CalcMode.SCIENTIFIC to "Scientific",
        CalcMode.MATRIX to "Matrix",
        CalcMode.STATS to "Stats"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { (mode, label) ->
            val isSelected = mode == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) AccentOrange else SurfacePanel)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (isSelected) androidx.compose.ui.graphics.Color.Black else TextSecondary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp
                )
            }
        }
    }
}
