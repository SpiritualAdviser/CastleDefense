package com.example.levels_game.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.levels_game.logic.ArcherAction
import com.example.levels_game.logic.Decorations
import com.example.levels_game.logic.GameOver
import com.example.levels_game.logic.GoblinFireAction
import com.example.levels_game.logic.LevelLogic
import com.example.levels_game.logic.Slots
import com.example.levels_game.logic.TntAction
import com.example.levels_game.logic.TowerAction
import com.example.levels_game.logic.WarriorAction
import com.example.towerdefense.config.GameConfig
import com.example.towerdefense.core.animation.SpriteAnimation
import com.example.towerdefense.core.sound.SoundController
import com.example.towerdefense.core.state.State
import com.example.towerdefense.core.travelPath.TravelController
import com.example.towerdefense.helper.ObjectBuilder
import com.example.towerdefense.helper.ScreenSize
import com.example.towerdefense.navigation.AppNavigation
import com.example.towerdefense.navigation.Routes
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.builders.Bridge
import com.example.towerdefense.objects.builders.Castle
import com.example.towerdefense.objects.builders.Tower
import com.example.towerdefense.objects.decor.Tree
import com.example.towerdefense.objects.persons.Archer
import com.example.towerdefense.objects.persons.Warrior
import com.example.towerdefense.objects.support.Field
import com.example.towerdefense.objects.support.LevelOption
import com.example.towerdefense.roomData.RoomDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LevelModel @Inject constructor(
    private val soundController: SoundController,
    private val roomDataRepository: RoomDataRepository,
    val screenSize: ScreenSize,
    private val objectBuilder: ObjectBuilder,
    private val travelController: TravelController,
    private val goblinFireAction: GoblinFireAction,
    private val tntAction: TntAction,
    private val archerAction: ArcherAction,
    private val warriorAction: WarriorAction,
    private val decorations: Decorations,
    private val towerAction: TowerAction,
    private val state: State,
    private val gameOver: GameOver,
    private val levelLogic: LevelLogic,
    private val navigation: AppNavigation,
    spriteAnimation: SpriteAnimation,
    val tower: Tower,
    private val slots: Slots
) : ViewModel() {

    val bridge = Bridge()
    val tree = Tree(spriteAnimation)
    val castle = Castle()
    val archer = Archer(spriteAnimation)
    val warrior = Warrior(spriteAnimation)
    private val battleArea = Field()
    private val battleAreaPadding = 3.dp
    val spacedByCastleAndBattleArea = (-30).dp

    private var inBattleField = false

    val archers = mutableStateListOf<Actor>()
    val warriors = mutableStateListOf<Actor>()
    val goblinsFire = mutableStateListOf<Actor>()
    val goblinsTnt = mutableStateListOf<Actor>()
    val bullets = mutableStateListOf<Actor>()
    val towers = mutableStateListOf<Actor>()
    val decors = mutableStateListOf<Actor>()

    private val enemies = mutableListOf<Actor>()
    private val defenses = mutableListOf<Actor>()
    private val barriers = mutableListOf<Actor>()

    var bridgeXDp by mutableStateOf(0.dp)
    var bridgeYDp by mutableStateOf(0.dp)
    private var levelReady = false
    private var levelRun = false
    var startTimer = mutableIntStateOf(5)
    var score = mutableIntStateOf(50)
    var playerName = mutableStateOf("")
    private var delayToCreate: Long = 30000L

    init {
        startLevel()
    }

    fun soundMute() {
        soundController.soundMute()
    }


    private fun startLevel() {
        GameConfig.gameOver = false
        levelRun = true
        setPlayerOnLevel()
        prepareLogicCore()
        runLoopToCreateEnemy()
        collectGameStage()
        runLevelLogic()
    }

    private fun setPlayerOnLevel() {
        val playerData = roomDataRepository.getActivePlayer()
        score.intValue = if (playerData.achievements < 50) 50 else playerData.achievements
        playerName.value = playerData.playerName
    }

    private fun savePlayerOnOutLevel() {
        viewModelScope.launch(Dispatchers.IO) {
            roomDataRepository.updateScore(score.intValue)
        }
    }

    private fun prepareLogicCore() {
        travelController.start(enemies, defenses, barriers, bridge, castle)
        goblinFireAction.start(defenses, castle, bridge)
        tntAction.start(defenses, castle, bridge, bullets)
        archerAction.start(archers, enemies, bullets)
        warriorAction.start(warriors, enemies)
    }

    override fun onCleared() {
        super.onCleared()
        levelRun = false
    }

    private fun runLoopToCreateEnemy() {
        viewModelScope.launch {
            levelLogic.startTimer(startTimer)

            while (levelRun) {
                val levelOptions = levelLogic.runLoopToCreateEnemy(delayToCreate)
                delayToCreate = levelOptions.delayToCreate
                createEnemy(levelOptions)
                startTimer.intValue = delayToCreate.toInt()
                delay(delayToCreate)
            }
        }
    }

    private fun createEnemy(options: LevelOption) {
        goblinFireAction.createGoblinFire(options.goblinNumber, battleArea, goblinsFire, enemies)
        tntAction.createGoblinTnt(options.tntNumber, battleArea, goblinsTnt, enemies)
    }

    private fun runLevelLogic() {
        val gameJob = viewModelScope.launch {
            while (levelRun) {
                makeFreeSlots()
                runEnemyLogic()
                runDefenseLogic()

                if (GameConfig.gameOver) {
                    gameOver(true)
                }
                delay(500)
            }
        }
    }

    private fun collectGameStage() {
        viewModelScope.launch {
            launch {
                state.onDead.collectLatest {
                    onDead(it)
                }
            }

            launch {
                state.onDeadAddScore.collectLatest {
                    levelLogic.addScore(it, score)
                    levelLogic.setAvailability(archer, tower, warrior, score.intValue)
                    isLevelWin()
                }
            }
        }
    }

    private fun onDead(actor: Actor) {
        levelLogic.onDead(actor, enemies, defenses, goblinsFire, goblinsTnt, warriors, archers)
    }

    private fun isLevelWin() {
        if (score.intValue > 10000) {
            gameOver(true)
        }
    }

    private fun makeFreeSlots() {
        slots.makeFreeSlots(defenses, enemies)
    }

    private fun runEnemyLogic() {
        goblinFireAction.runLogic(viewModelScope, battleArea.y)
        tntAction.runLogic(viewModelScope, battleArea.y)
    }

    private suspend fun runDefenseLogic() {
        archerAction.runLogic()
        warriorAction.runLogic()
    }

    fun startShotAnimation(bullet: Actor) {
        bullet.x = bullet.destination.x
        bullet.y = bullet.destination.y
    }

    fun onShotEnd(bullet: Actor) {
        bullet.reachDest = true
    }

    fun onDragStart(item: Actor) {
        if (item.canDrag) {
//            Log.d("my", item.canDrag.toString())
            item.zIndex.floatValue = 9999F
            item.y -= 50
        }
    }

    fun onDrag(dragAmount: Offset, item: Actor) {
        if (item.canDrag) {
            item.x += dragAmount.x
            item.y += dragAmount.y

            inBattleField = when (item) {
                is Archer -> onArcherDrag(item)
                else -> onDefaultDrag(item)
            }
        }
    }

    private fun onArcherDrag(archer: Archer): Boolean {
        val defense = levelLogic.getDefenseCollision(archer, defenses)
        val inBattleArea = levelLogic.checkIntoBattleArea(archer, battleArea)
        val inFreeArea =
            archerAction.onArcherDrag(archer, defense, inBattleArea)
        return inFreeArea
    }

    private fun onDefaultDrag(item: BaseObject): Boolean {
        var inFreeArea = true
        val inBattleArea = levelLogic.checkIntoBattleArea(item, battleArea)
        val defenseItemOnCollision = levelLogic.getDefenseCollision(item, defenses)

        if (defenseItemOnCollision != null || !inBattleArea) {
            item.needTint.value = true
            inFreeArea = false
        } else {
            item.needTint.value = false
        }
        return inFreeArea
    }

    fun onDragEnd(item: Actor) {
        if (item.canDrag) {
            item.zIndex.floatValue = 0F

            if (inBattleField) {
                moveToBattleArea(item)
                levelLogic.changeScore(score, item)
                levelLogic.setAvailability(archer, tower, warrior, score.intValue)
                playSound(item)
            } else {
                item.needTint.value = false
                soundController.seyNever()
            }
            item.x = 0F
            item.y = 0f
        }
    }

    private fun moveToBattleArea(item: Actor) {
        val placeForArcher = item.defenseSlot

        if (placeForArcher == null) {
            val newItem = objectBuilder.moveToBattleArea(item, null)
            showOnScreen(newItem)
            barriers.add(newItem)
            defenses.add(newItem)

        } else {
            val newItem = objectBuilder.moveToBattleArea(item, placeForArcher)

            when (placeForArcher) {
                is Tower -> {
                    towerAction.addToDefenseSlot(newItem, placeForArcher) { showOnScreen(newItem) }
                }
            }
        }
    }

    private fun playSound(item: Actor) {
        when (item) {
            is Tower -> soundController.seyPositiveBuilding()
            is Warrior -> soundController.seyPositive()
            is Archer -> soundController.seyPositive()
        }
    }

    private fun showOnScreen(actor: Actor) {
        when (actor) {
            is Tower -> towers.add(actor)
            is Archer -> archers.add(actor)
            is Warrior -> warriors.add(actor)
        }
    }

    private fun gameOver(needGoHome: Boolean = false) {
        levelRun = false
        GameConfig.gameOver = true
        gameOver.gameLogicStop(defenses, enemies, barriers)
        gameOver.composeStop(archers, warriors, goblinsFire, goblinsTnt, towers, decors, bullets)
        if (needGoHome) {
            viewModelScope.launch {
                delay(3000)
                goToHomeScreen()
            }
        }
    }

    fun goToHomeScreen() {
        savePlayerOnOutLevel()
        gameOver()
        viewModelScope.cancel()
        navigation.getNavController().navigate(Routes.HomeScreen.route) {
            popUpTo(Routes.HomeScreen.route)
            launchSingleTop = true
        }
        soundController.playMainTheme()
    }


    fun onPlacedCastleArea(layoutCoordinates: LayoutCoordinates) {
        moveBridgeToX(layoutCoordinates)
        objectBuilder.setOffsetBattleArea(layoutCoordinates)
    }

    fun onPlacedBattleArea(coordinates: LayoutCoordinates) {
        battleArea.width =
            screenSize.floatToDp(coordinates.size.width.toFloat()) - battleAreaPadding * 2
        battleArea.height =
            screenSize.floatToDp(coordinates.size.height.toFloat()) - battleAreaPadding * 2

        battleArea.x = coordinates.positionOnScreen().x + screenSize.dpToFloat(battleAreaPadding)
        battleArea.y = coordinates.positionOnScreen().y + screenSize.dpToFloat(battleAreaPadding)

        if (!levelReady) {
            setScene(coordinates)
            levelReady = true
        }
    }

    fun onPlacedCastle(layoutCoordinates: LayoutCoordinates) {
        moveBridgeToY(layoutCoordinates)
        slots.setSlotsOnCastle(castle, layoutCoordinates, battleArea)
    }

    fun onPlacedBridge(coordinates: LayoutCoordinates) {
        bridge.xGlobal = coordinates.positionOnScreen().x
        bridge.yGlobal = coordinates.positionOnScreen().y
        slots.setSlotsOnBridge(bridge, coordinates, battleArea)
    }

    fun onPlacedItemInCastle(layoutCoordinates: LayoutCoordinates, item: BaseObject) {
        item.xGlobal = layoutCoordinates.positionOnScreen().x
        item.yGlobal = layoutCoordinates.positionOnScreen().y
    }

    fun setSlotsOnPlacedItemInBattle(item: Actor, layoutCoordinates: LayoutCoordinates) {
        if (item.slotsCloseAttack.isEmpty()) {
            slots.setSlotsInBattleArea(item, layoutCoordinates)
        }
    }

    private fun moveBridgeToX(coordinates: LayoutCoordinates) {
        bridgeXDp =
            screenSize.floatToDp(coordinates.positionOnScreen().x + coordinates.size.width) -
                    (bridge.width / 2) - 8.dp
    }

    private fun moveBridgeToY(coordinates: LayoutCoordinates) {
        bridgeYDp = screenSize.floatToDp(
            coordinates.positionOnScreen().y + coordinates.size.height
        ) - bridge.height / 4
    }

    private fun setScene(battleArea: LayoutCoordinates) {
        decorations.moveDecoration(battleArea, decors)
    }
}
