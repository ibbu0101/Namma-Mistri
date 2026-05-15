package com.nammamistri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nammamistri.ui.MainScreen
import com.nammamistri.ui.MainViewModel
import com.nammamistri.ui.MainViewModelFactory
import com.nammamistri.ui.theme.NammaMistriTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val app = application as NammaMistriApp
        
        setContent {
            NammaMistriTheme {
                val viewModel: MainViewModel = viewModel(
                    factory = MainViewModelFactory(app.repository)
                )
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
