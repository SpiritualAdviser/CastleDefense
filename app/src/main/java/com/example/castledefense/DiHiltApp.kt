package com.example.castledefense

import android.app.Application
import androidx.compose.ui.text.intl.Locale
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DiHiltApp : Application() {

    override fun onCreate() {
        val currentLocale = Locale.current.language
        super.onCreate()
    }
}