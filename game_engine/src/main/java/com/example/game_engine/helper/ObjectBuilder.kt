package com.example.game_engine.helper

import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.dp
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.builders.Bridge
import com.example.game_engine.objects.support.Field
import com.example.game_engine.objects.builders.Tower
import com.example.game_engine.objects.bulets.Arrow
import com.example.game_engine.objects.bulets.TntExplosion
import com.example.game_engine.objects.decor.Bush
import com.example.game_engine.objects.decor.Mushroom
import com.example.game_engine.objects.decor.PumpkinOne
import com.example.game_engine.objects.decor.PumpkinTwo
import com.example.game_engine.objects.decor.Scarecrow
import com.example.game_engine.objects.decor.Tree
import com.example.game_engine.objects.persons.Archer
import com.example.game_engine.objects.persons.GoblinFire
import com.example.game_engine.objects.persons.Tnt
import com.example.game_engine.objects.persons.Warrior
import javax.inject.Inject

class ObjectBuilder @Inject constructor(
    private val spriteAnimation: SpriteAnimation,
    private val screenSize: ScreenSize
) {
    var offsetBattleAreaX = 0F
    var offsetBattleAreaY = 0F

    fun createTargets(numberOfTargets: Int): MutableList<Tower> {
        val targets = mutableListOf<Tower>()
        var offsetTarget = 50F
        for (n in 0 until numberOfTargets) {
            val target = Tower(spriteAnimation)
            target.x = offsetTarget
            targets.add(target)
            offsetTarget += 130
        }
        return targets
    }

    fun createBarriers(numberOfBarriers: Int): MutableList<Field> {
        val fields = mutableListOf<Field>()
        var offsetTarget = 170F
        for (n in 0 until numberOfBarriers) {
            val field = Field()
            field.sprite = spriteAnimation.getSprite("bg_close_brick.json")
            field.x = offsetTarget
            fields.add(field)
            offsetTarget += 130
        }
        return fields
    }

    fun createTrees(numberOfBarriers: Int): MutableList<Actor> {
        val trees = mutableListOf<Actor>()
        for (n in 0 until numberOfBarriers) {
            val tree = Tree(spriteAnimation)
            tree.sprite = spriteAnimation.getSprite("tree.json")
            trees.add(tree)
        }
        return trees
    }

    fun createDecor(
        bushNumber: Int,
        mushroomNumber: Int,
        pumpkinOneNumber: Int,
        pumpkinTwoNumber: Int,
        scarecrowNumber: Int
    ): MutableList<Actor> {
        val decors = mutableListOf<Actor>()

        for (n in 0 until bushNumber) {
            val bush = Bush(spriteAnimation)
            decors.add(bush)
        }

        for (n in 0 until mushroomNumber) {
            val mushroom = Mushroom(spriteAnimation)
            decors.add(mushroom)
        }

        for (n in 0 until pumpkinOneNumber) {
            val pumpkinOne = PumpkinOne(spriteAnimation)
            decors.add(pumpkinOne)
        }

        for (n in 0 until pumpkinTwoNumber) {
            val pumpkinTwo = PumpkinTwo(spriteAnimation)
            decors.add(pumpkinTwo)
        }

        decors.shuffle()

        for (n in 0 until scarecrowNumber) {
            val scarecrow = Scarecrow(spriteAnimation)
            decors.add(scarecrow)
        }
        return decors
    }

    fun createGoblinFire(numberOfEnemy: Int, battleArea: Field? = null): MutableList<Actor> {
        val enemies = mutableListOf<Actor>()
        val padding = 100.dp

        for (n in 0 until numberOfEnemy) {
            val enemy = GoblinFire(spriteAnimation)
            battleArea?.let {
                val x = screenSize.dpToFloat(it.width) + screenSize.dpToFloat(enemy.width)
                val y =
                    (it.y.toInt()..screenSize.dpToFloat(it.height - padding).toInt()).random()

                enemy.x = x - 200
                enemy.y = y.toFloat()
            }
            enemies.add(enemy)
        }
        return enemies
    }

    fun createGoblinTnt(numberOfEnemy: Int, battleArea: Field? = null): MutableList<Actor> {
        val enemies = mutableListOf<Actor>()
        val padding = 80.dp

        for (n in 0 until numberOfEnemy) {
            val enemy = Tnt(spriteAnimation)
            battleArea?.let {
                val x = screenSize.dpToFloat(it.width) + screenSize.dpToFloat(enemy.width)
                val y =
                    (it.y.toInt()..screenSize.dpToFloat(it.height - padding).toInt()).random()

                enemy.x = x - 200
                enemy.y = y.toFloat()
            }
            enemies.add(enemy)
        }
        return enemies
    }

    fun createArrow(numberOfEnemy: Int, attacker: BaseObject): Arrow {
        val arrow = Arrow()
        var offsetX = 0F
        var offsetY = 0F

        when (attacker) {
            is Archer -> {
                offsetX = -30F
                offsetY = 20F
            }
        }

        for (n in 0 until numberOfEnemy) {
            val centerX = getCenterX(attacker, offsetX)
            val centerY = getCenterY(attacker, offsetY)

            arrow.x = centerX
            arrow.y = centerY

        }
        return arrow
    }

    fun createTntExplosion(numberOfEnemy: Int, attacker: BaseObject): TntExplosion {
        val tntExplosion = TntExplosion(spriteAnimation)
        var offsetX = 0F
        var offsetY = 0F

        when (attacker) {
            is Archer -> {
                offsetX = -30F
                offsetY = 20F
            }

            is Tnt -> {
                offsetX = -35F
                offsetY = -55F
            }
        }

        for (n in 0 until numberOfEnemy) {
            val centerX = getCenterX(attacker, offsetX)
            val centerY = getCenterY(attacker, offsetY)

            tntExplosion.x = centerX
            tntExplosion.y = centerY

        }
        return tntExplosion
    }

    private fun getCenterX(attacker: BaseObject, offsetX: Float): Float {
        val x = attacker.x + screenSize.dpToFloat(attacker.width / 2) + offsetX
        return x
    }

    private fun getCenterY(attacker: BaseObject, offsetY: Float): Float {
        val y = attacker.y + screenSize.dpToFloat(attacker.height / 2) + offsetY
        return y
    }

    fun moveToBattleArea(
        model: Actor,
        placeOnBattleField: Actor?,
    ): Actor {
        val newModel = when (model) {
            is Tower -> createTower(model)
            is Archer -> createArcher(model)
            is Warrior -> createWarrior(model)
            else -> Bridge()
        }

        newModel.x = model.xGlobal - offsetBattleAreaX
        newModel.y = model.yGlobal - offsetBattleAreaY

        newModel.xGlobal = model.xGlobal
        newModel.yGlobal = model.yGlobal

        newModel.zIndex.floatValue = model.yGlobal + screenSize.dpToFloat(model.paddingZIndex.top)

        placeOnBattleField?.let { placeOnActor ->
            connectToActor(placeOnActor, newModel)
        }

        return newModel
    }

    private fun connectToActor(placeOnActor: Actor, newModel: Actor) {

        var offsetX = placeOnActor.xGlobal - offsetBattleAreaX
        var offsetY = placeOnActor.yGlobal - offsetBattleAreaY

        when (newModel) {
            is Archer -> {
                offsetX += screenSize.dpToFloat(5.dp).toInt()
                offsetY -= screenSize.dpToFloat(37.dp).toInt()
            }
        }

        newModel.x = offsetX
        newModel.y = offsetY
        newModel.xGlobal = offsetX
        newModel.yGlobal = offsetY
        newModel.zIndex.floatValue = placeOnActor.zIndex.floatValue + 1
    }

    private fun createTower(model: Tower): Tower {
        val tower = Tower(spriteAnimation)
        return tower
    }

    private fun createArcher(model: Archer): Archer {
        val archer = Archer(spriteAnimation)
        return archer
    }

    private fun createWarrior(model: Warrior): Warrior {
        val warrior = Warrior(spriteAnimation)
        return warrior
    }

    fun setOffsetBattleArea(coordinates: LayoutCoordinates) {
        offsetBattleAreaX =
            coordinates.positionOnScreen().x + coordinates.size.width
        offsetBattleAreaY = coordinates.positionOnScreen().y
    }

}