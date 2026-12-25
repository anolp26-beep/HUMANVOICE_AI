package com.humanvoice.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.humanvoice.ai.ui.HumanVoiceApp
import com.humanvoice.ai.ui.HumanVoiceViewModel
import com.humanvoice.ai.ui.theme.HumanVoiceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HumanVoiceTheme {
                val vm: HumanVoiceViewModel = viewModel()
                HumanVoiceApp(viewModel = vm)
            }
        }
    }
}
