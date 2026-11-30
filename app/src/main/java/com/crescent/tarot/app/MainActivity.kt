package com.crescent.tarot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crescent.tarot.app.ui.CrescentApp
import com.crescent.tarot.app.ui.CrescentViewModel
import com.crescent.tarot.app.ui.theme.CrescentTarotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrescentTarotTheme {
                val app = application as CrescentTarotApp
                val factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        CrescentViewModel(app.journalStore) as T
                }
                val viewModel: CrescentViewModel = viewModel(factory = factory)
                CrescentApp(viewModel)
            }
        }
    }
}
