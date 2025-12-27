package com.example.levels_game.logic

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.dp
import com.example.towerdefense.helper.ScreenSize
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.builders.Bridge
import com.example.towerdefense.objects.builders.Castle
import com.example.towerdefense.objects.support.Field
import com.example.towerdefense.objects.support.Position
import com.example.towerdefense.objects.support.Step
import javax.inject.Inject

class Slots @Inject constructor(
    private val screenSize: ScreenSize
) {

    fun setSlotsOnBridge(bridge: Bridge, coordinates: LayoutCoordinates, battleArea: Field) {
        bridge.slotsCloseAttack.clear()
        bridge.slotsLongAttack.clear()
        val xParent = coordinates.positionOnScreen().x - battleArea.x
        val yParent =
            coordinates.positionOnScreen().y + screenSize.dpToFloat(bridge.height / 2) - screenSize.dpToFloat(
                30.dp
            )

        var x = xParent
        var y = yParent
        val slotLeft = Step(x, y, slotPosition = Position.LEFT)

        x = xParent + screenSize.dpToFloat(bridge.width)
        y = yParent
        val slotRight = Step(x, y, slotPosition = Position.RIGHT)

        bridge.slotsCloseAttack.add(slotRight)
        bridge.slotsCloseAttack.add(slotLeft)
        bridge.slotsLongAttack.add(slotRight)
        bridge.slotsLongAttack.add(slotLeft)
    }

    fun setSlotsOnCastle(castle: Castle, coordinates: LayoutCoordinates, battleArea: Field) {
        castle.slotsCloseAttack.clear()
        castle.slotsLongAttack.clear()
        val xParent = coordinates.positionOnScreen().x - battleArea.x
        val yParent =
            coordinates.positionOnScreen().y + screenSize.dpToFloat(castle.height)

        val x = xParent + screenSize.dpToFloat(castle.width / 2)
        val y = yParent
        val slotDown = Step(x, y, slotPosition = Position.DOWN)
        val slotLongDown = Step(x, y, slotPosition = Position.RIGHT)
        castle.slotsCloseAttack.add(slotDown)
        castle.slotsLongAttack.add(slotLongDown)
    }

    fun setSlotsInBattleArea(item: Actor, coordinates: LayoutCoordinates) {

        val startPadding = screenSize.dpToFloat(item.paddingTargetSlot.start)
        val topPadding = screenSize.dpToFloat(item.paddingTargetSlot.top)
        val endPadding = screenSize.dpToFloat(item.paddingTargetSlot.end)
        val downPadding = screenSize.dpToFloat(item.paddingTargetSlot.down)

        val xParent = coordinates.positionInParent().x + startPadding
        val yParent = coordinates.positionInParent().y + topPadding

        val widthPadding = startPadding + endPadding
        val heightPadding = topPadding + downPadding

        val width = coordinates.size.width.toFloat() - widthPadding
        val height = coordinates.size.height.toFloat() - heightPadding

        var x = xParent
        var y = yParent + (height / 2) + (-10..10).random()
        val slotLeft = Step(x, y, slotPosition = Position.LEFT)

        x = xParent + (width)
        y = yParent + (height / 2) + (-10..10).random()
        val slotRight = Step(x, y, slotPosition = Position.RIGHT)

        x = xParent + (width / 2) + (-20..20).random()
        y = yParent + (height) + (-10..10).random()
        val slotDown = Step(x, y, slotPosition = Position.DOWN)

        x = xParent + (width / 2)
        y = yParent
        val sloTop = Step(x, y, slotPosition = Position.DOWN)

        x = xParent
        y = yParent + (height / 2) + (-20..20).random()
        val slotLongLeft = Step(x, y, slotPosition = Position.LEFT)

        x = xParent - (width / 2)
        y = yParent + (height / 2) + (-20..20).random()
        val slotLongRight = Step(x, y, slotPosition = Position.RIGHT)

        item.slotsCloseAttack.add(slotLeft)
        item.slotsCloseAttack.add(slotDown)
        item.slotsCloseAttack.add(slotRight)
        item.slotsLongAttack.add(slotLongLeft)
        item.slotsLongAttack.add(slotLongRight)
    }

    fun makeFreeSlots(defenses: MutableList<Actor>, enemies: MutableList<Actor>) {
        defenses.forEach { defense ->
            defense.slotsCloseAttack.forEach { slot ->
                slot.itemIdList.forEach { stringId ->
                    enemies.find { it.onDestroy && it.id == stringId }?.let { dd ->
                        slot.itemIdList.remove(stringId)
                    }
                }
            }

            defense.slotsLongAttack.forEach { slotL ->
                slotL.itemIdList.forEach { stringId ->
                    enemies.find { it.onDestroy && it.id == stringId }?.let { dd ->
                        slotL.itemIdList.remove(stringId)
                    }
                }
            }
        }
    }
}