package com.example.game_engine.core.helper

import kotlinx.coroutines.delay
import javax.inject.Inject

class Debugger @Inject constructor() {

    suspend fun pretendRandomToBeDelay(min:Int, max:Int) {
            val delayR = (min..max).random().toLong()
            delay(delayR)
    }
}