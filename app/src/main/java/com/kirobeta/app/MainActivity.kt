package com.kirobeta.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kirobeta.app.ui.home.ErrorState
import com.kirobeta.app.ui.home.HomeScreen
import com.kirobeta.app.ui.home.LoadingState
import com.kirobeta.app.ui.theme.KiroTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val MINUTE = 60_000L

class MainActivity : ComponentActivity() {
    private val home: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fresh data when the app comes back, then every five minutes while it is visible.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                home.refreshIfOlderThan(MINUTE)
                while (true) {
                    delay(5 * MINUTE)
                    home.load()
                }
            }
        }

        setContent {
            // White or near black, following the device.
            val dark = isSystemInDarkTheme()
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }

            KiroTheme(dark) {
                val feed = home.feed
                val error = home.error
                when {
                    feed != null -> HomeScreen(feed, home.refreshing) { home.load(pulled = true) }
                    error != null -> ErrorState(error) { home.load() }
                    else -> LoadingState()
                }
            }
        }
    }
}
