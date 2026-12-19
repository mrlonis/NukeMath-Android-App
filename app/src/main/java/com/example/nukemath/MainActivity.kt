package com.example.nukemath

import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nukemath.ui.NukeMathScreen
import com.example.nukemath.ui.NukeMathViewModel
import com.example.nukemath.ui.theme.NukeMathTheme

class MainActivity : ComponentActivity() {
    private val viewModel: NukeMathViewModel by viewModels { NukeMathViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        keepSplashScreenUntilLoaded()
        setContent {
            NukeMathTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                NukeMathScreen(state = state, actions = viewModel)
            }
        }
    }

    /**
     * Keeps the system splash screen up until the saved settings have loaded, so the first frame
     * already shows the saved wattage, or the Settings sheet on first launch. The iOS app reads
     * its settings instantly; DataStore reads them in the background.
     */
    private fun keepSplashScreenUntilLoaded() {
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    if (viewModel.uiState.value.isLoading) return false
                    content.viewTreeObserver.removeOnPreDrawListener(this)
                    return true
                }
            },
        )
    }
}
