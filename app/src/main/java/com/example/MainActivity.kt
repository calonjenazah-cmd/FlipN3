package com.example

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.FlipDeckApp
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        handleLaunchIntent(intent)
        viewModel.refreshDiagnostics(this)

        setContent {
            FlipDeckApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
        viewModel.refreshDiagnostics(this)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDiagnostics(this)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Smoothly update cover/main display telemetry when folding or unfolding OPPO Find N3 Flip
        viewModel.refreshDiagnostics(this)
    }

    private fun handleLaunchIntent(launchIntent: Intent?) {
        if (launchIntent?.getBooleanExtra(EXTRA_OPEN_SEARCH, false) == true) {
            viewModel.openSearch()
            launchIntent.removeExtra(EXTRA_OPEN_SEARCH)
        }
    }

    companion object {
        const val EXTRA_OPEN_SEARCH = "com.example.EXTRA_OPEN_SEARCH"
    }
}
