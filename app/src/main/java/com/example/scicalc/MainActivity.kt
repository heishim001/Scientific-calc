package com.example.scicalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.scicalc.ui.CalculatorApp
import com.example.scicalc.ui.theme.SciCalcTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SciCalcTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorApp(viewModel)
                }
            }
        }
    }
}
