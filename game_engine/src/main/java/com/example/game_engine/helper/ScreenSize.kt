package com.example.game_engine.helper

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScreenSize @Inject constructor() {
    var screenWidthPx = 0
    var screenHeightPx = 0
    var screenWidthDp = 0.dp
    var screenHeightDp = 0.dp
    var density = 0f
    var isPortraitMode: Boolean = true

    init {
        Log.d("my", "ScreenSize_init")
    }

    @Composable
    fun GetScreenSize() {
//        Log.d("my", "resize")
        val displayMetrics = LocalContext.current.resources.displayMetrics

        // Width and height of screen
        screenWidthPx = displayMetrics.widthPixels
        screenHeightPx = displayMetrics.heightPixels
        // Device density
        density = displayMetrics.density

        LocalDensity.current
        val configuration = LocalConfiguration.current
        screenWidthDp = configuration.screenWidthDp.dp
        screenHeightDp = configuration.screenHeightDp.dp

        isPortraitMode = screenWidthDp > screenHeightDp
    }

    fun dpToFloat(dp: Dp): Float {
        return dp.value * density
    }

    fun floatToDp(float: Float): Dp {
        return (float / density).dp
    }
}



