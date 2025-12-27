package com.example.game_engine.objects.support

data class Corner(var cos: Float, var sin: Float, var cornerRad: Float, var radius: Float) {


    val cornerDegrees: Double
        get(): Double {
            val angle = Math.toDegrees(cornerRad.toDouble())
            return angle
        }


}