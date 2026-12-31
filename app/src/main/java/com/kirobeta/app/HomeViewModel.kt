package com.kirobeta.app

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kirobeta.app.data.AniListRepository
import com.kirobeta.app.data.HomeFeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/** Holds the live feed across rotation. Nothing is saved to disk. */
class HomeViewModel : ViewModel() {
    private val repository = AniListRepository()
    private var loadedAt = 0L
    private var busy = false

    var feed by mutableStateOf<HomeFeed?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var refreshing by mutableStateOf(false)
        private set

    fun refreshIfOlderThan(millis: Long) {
        if (feed == null || SystemClock.elapsedRealtime() - loadedAt >= millis) load()
    }

    fun load(pulled: Boolean = false) {
        if (busy) return
        busy = true
        refreshing = pulled
        error = null
        viewModelScope.launch {
            try {
                feed = withContext(Dispatchers.IO) { repository.load() }
                loadedAt = SystemClock.elapsedRealtime()
            } catch (e: IOException) {
                // What is already on screen stays there.
                if (feed == null) error = e.message ?: "Check your internet connection"
            } finally {
                busy = false
                refreshing = false
            }
        }
    }
}
