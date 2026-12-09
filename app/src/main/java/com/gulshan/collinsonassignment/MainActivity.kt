package com.gulshan.collinsonassignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.gulshan.collinsonassignment.presentation.mvi.WeatherViewModel
import com.gulshan.collinsonassignment.presentation.ui.WeatherScreen
import com.gulshan.collinsonassignment.ui.theme.CollinsonAssignmentTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CollinsonAssignmentTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: WeatherViewModel = koinViewModel()
                    WeatherScreen(viewModel = viewModel)
                }
            }
        }
    }
}
