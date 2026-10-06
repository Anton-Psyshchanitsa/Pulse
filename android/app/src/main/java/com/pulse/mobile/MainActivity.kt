package com.pulse.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pulse.mobile.data.DemoEventRepository
import com.pulse.mobile.presentation.PulseViewModel
import com.pulse.mobile.presentation.PulseViewModelFactory
import com.pulse.mobile.ui.PulseApp
import com.pulse.mobile.ui.theme.PulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulseTheme {
                val viewModel: PulseViewModel = viewModel(
                    factory = PulseViewModelFactory(DemoEventRepository())
                )
                PulseApp(viewModel)
            }
        }
    }
}
