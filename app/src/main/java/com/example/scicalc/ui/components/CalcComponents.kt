package com.example.scicalc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.ui.theme.AccentBlue
import com.example.scicalc.ui.theme.ErrorRed
import com.example.scicalc.ui.theme.SurfacePanel
import com.example.scicalc.ui.theme.TextPrimary
import com.example.scicalc.ui.theme.TextSecondary

@Composable
fun CalcDisplay(
    expression: String,
    result: String,
    error: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfacePanel)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = expression.ifEmpty { "0" },
            color = TextSecondary,
            fontSize = 22.sp,
            textAlign = TextAlign.End,
            maxLines = 3
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (error != null) {
            Text(
                text = error,
                color = ErrorRed,
                fontSize = 16.sp,
                textAlign = TextAlign.End
            )
        } else {
            Text(
                text = result,
                color = TextPrimary,
                fontWeight = FontWeight.Light,
                fontSize = 42.sp,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
    }
}

enum class KeyStyle { NUMBER, OPERATOR, FUNCTION, ACCENT, EQUALS }

@Composable
fun CalcKey(
    label: String,
    style: KeyStyle = KeyStyle.NUMBER,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when (style) {
        KeyStyle.NUMBER -> com.example.scicalc.ui.theme.SurfaceKey
        KeyStyle.OPERATOR -> com.example.scicalc.ui.theme.SurfaceKeyAlt
        KeyStyle.FUNCTION -> com.example.scicalc.ui.theme.SurfaceKeyAlt
        KeyStyle.ACCENT -> AccentBlue
        KeyStyle.EQUALS -> com.example.scicalc.ui.theme.AccentOrange
    }
    val fg = when (style) {
        KeyStyle.ACCENT, KeyStyle.EQUALS -> Color.Black
        else -> TextPrimary
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp
        )
    }
}

@Composable
fun LabeledNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(
            color = TextPrimary,
            textAlign = TextAlign.Center,
            fontSize = 16.sp
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SurfacePanel,
            unfocusedContainerColor = SurfacePanel,
            focusedIndicatorColor = AccentBlue,
            unfocusedIndicatorColor = TextSecondary
        )
    )
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        color = TextSecondary,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}
