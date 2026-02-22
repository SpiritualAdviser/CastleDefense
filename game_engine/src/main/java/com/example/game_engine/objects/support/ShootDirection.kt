package com.example.game_engine.objects.support

class ShootDirection {
    var cornerDegrees: Float = 0F
    var lengthToTarget: Float = 0F
    var direction = StringDirection.RIGHT
}

enum class StringDirection {
    LEFT,
    RIGHT,
    UP,
    DOWN,
    LEFT_UP,
    LEFT_DOWN,
    RIGHT_UP,
    RIGHT_DOWN,
}
