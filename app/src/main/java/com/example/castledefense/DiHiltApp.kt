package com.example.castledefense

import android.app.Application
import androidx.compose.ui.text.intl.Locale
import com.example.game_engine.core.animation.SpriteAnimation
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class DiHiltApp : Application() {


    override fun onCreate() {
        val currentLocale = Locale.current.language
        super.onCreate()
    }
}