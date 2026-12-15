package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CalculatorStudioScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.theme.SciCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SciCalcTheme {
                val calculatorViewModel: CalculatorViewModel = viewModel()
                CalculatorStudioScreen(viewModel = calculatorViewModel)
            }
        }
    }
}
