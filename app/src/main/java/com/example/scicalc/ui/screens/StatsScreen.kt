package com.example.scicalc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.CalculatorViewModel
import com.example.scicalc.ui.components.SectionLabel
import com.example.scicalc.ui.theme.AccentGreen
import com.example.scicalc.ui.theme.ErrorRed
import com.example.scicalc.ui.theme.SurfacePanel
import com.example.scicalc.ui.theme.TextPrimary
import com.example.scicalc.ui.theme.TextSecondary

@Composable
fun StatsScreen(viewModel: CalculatorViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            SectionLabel("Enter data (comma or space separated)")
            OutlinedTextField(
                value = viewModel.statsInput,
                onValueChange = { viewModel.statsInput = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. 4, 8, 6, 5, 3, 9, 7", color = TextSecondary) },
                textStyle = androidx.compose.ui.text.TextStyle(color = TextPrimary, fontSize = 16.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                minLines = 3,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SurfacePanel,
                    unfocusedContainerColor = SurfacePanel,
                    focusedIndicatorColor = AccentGreen,
                    unfocusedIndicatorColor = TextSecondary
                )
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(AccentGreen)
                .clickable { viewModel.computeStats() }
                .padding(vertical = 14.dp)
                .fillMaxWidth(),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(text = "Compute", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfacePanel)
                .padding(16.dp)
        ) {
            SectionLabel("Results")
            if (viewModel.statsErrorText != null) {
                Text(text = viewModel.statsErrorText ?: "", color = ErrorRed, fontSize = 14.sp)
            } else {
                Text(
                    text = viewModel.statsResultText.ifEmpty { "—" },
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
