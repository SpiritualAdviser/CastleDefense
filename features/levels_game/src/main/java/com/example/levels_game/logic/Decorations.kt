package com.example.levels_game.logic

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import com.example.towerdefense.helper.ObjectBuilder
import com.example.towerdefense.helper.ScreenSize
import com.example.towerdefense.objects.Actor
import javax.inject.Inject

class Decorations @Inject constructor(
    private val objectBuilder: ObjectBuilder,
    private val screenSize: ScreenSize
) {
    fun moveDecoration(battleArea: LayoutCoordinates, decors: MutableList<Actor>) {
        createTree(battleArea, decors)
        createDecors(battleArea, decors)
    }

    private fun createTree(battleArea: LayoutCoordinates, barriers: MutableList<Actor>) {
        val trees = objectBuilder.createTrees(3)
        moveOnScene(battleArea, trees)
        barriers.addAll(trees)
    }

    private fun createDecors(battleArea: LayoutCoordinates, barriers: MutableList<Actor>) {
        val decors = objectBuilder.createDecor(3, 2, 1, 1, 1)
        moveOnScene(battleArea, decors)
        barriers.addAll(decors)
    }

    private fun moveOnScene(battleArea: LayoutCoordinates, decors: MutableList<Actor>) {
        val partFieldX = (battleArea.size.width - 350) / decors.size
        val offsetStart = 40
        val offsetTop = 20
        decors.forEachIndexed { index, decor ->
            val bottomY =
                (battleArea.size.height - battleArea.positionOnScreen().y - screenSize.dpToFloat(
                    decor.height
                ))
            decor.x = (offsetStart + (partFieldX * index)..offsetStart + partFieldX * (index + 1)).random()
                .toFloat()
            decor.y = (offsetTop..(bottomY).toInt()).random().toFloat()
            decor.zIndex.floatValue =
                decor.y + battleArea.positionOnScreen().y + screenSize.dpToFloat(decor.paddingZIndex.top)
        }
    }
}