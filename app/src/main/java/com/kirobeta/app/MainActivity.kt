package com.kirobeta.app

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.kirobeta.app.data.AniListRepository
import com.kirobeta.app.data.HomeFeed
import com.kirobeta.app.ui.home.ErrorState
import com.kirobeta.app.ui.home.LoadingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.mutableIntStateOf
import com.kirobeta.app.ui.home.HomeScreen
import com.kirobeta.app.ui.theme.KiroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("kirobeta", Context.MODE_PRIVATE)
        val repository = AniListRepository(cacheDir)

        setContent {
            val systemDark = isSystemInDarkTheme()
            // Follows the system until the user picks a theme.
            var choice by remember {
                mutableStateOf(if (prefs.contains("dark")) prefs.getBoolean("dark", true) else null)
            }
            val dark = choice ?: systemDark

            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }

            var feed by remember { mutableStateOf<HomeFeed?>(null) }
            var error by remember { mutableStateOf<String?>(null) }
            var attempt by remember { mutableIntStateOf(0) }

            LaunchedEffect(attempt) {
                error = null
                try {
                    feed = withContext(Dispatchers.IO) { repository.load(attempt > 0) }
                } catch (e: java.io.IOException) {
                    error = e.message ?: "Check your internet connection"
                }
            }

            KiroTheme(dark) {
                val current = feed
                val failure = error
                when {
                    current != null -> HomeScreen(
                        feed = current,
                        dark = dark,
                        onToggleTheme = {
                            choice = !dark
                            prefs.edit().putBoolean("dark", !dark).apply()
                        },
                        onRefresh = { attempt++ },
                    )
                    failure != null -> ErrorState(failure) { attempt++ }
                    else -> LoadingState()
                }
            }
        }
    }
}
