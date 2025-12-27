package com.example.game_engine.objects.support

import com.example.game_engine.objects.BaseObject


data class Step(
    var x: Float,
    var y: Float,
    var collideObjID: String? = null,
    var collideObj: BaseObject? = null,
    var onFreeStep: Boolean = false,
    var itemIdList: MutableList<String> = mutableListOf(),
    var slotPosition: Position = Position.NONE,
    var directionMoving: Position = Position.NONE
)