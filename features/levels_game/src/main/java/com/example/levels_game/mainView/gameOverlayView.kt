package com.example.levels_game.mainView

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.persons.Archer
import com.example.levels_game.R
import com.example.levels_game.models.LevelModel
import com.example.levels_game.supportView.BuildArea
import com.example.levels_game.supportView.Castle

@Composable
fun GameOverlay() {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp, 30.dp, 0.dp, 10.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        CastleArea()
        BattleArea()
    }
}

@Composable
fun CastleArea(levelModel: LevelModel = hiltViewModel()) {
    Column(
        modifier = Modifier
//           .zIndex(3F)
            .width(200.dp)
            .fillMaxHeight()
//            .border(2.dp, Color.Magenta)
            .onPlaced { levelModel.onPlacedCastleArea(it) },
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(levelModel.spacedByCastleAndBattleArea)
    ) {
        BuildArea()
        Castle()
    }
}

@Composable
fun BattleArea(levelModel: LevelModel = hiltViewModel()) {
    Box(
        Modifier
            .fillMaxSize()
            .onPlaced { levelModel.onPlacedBattleArea(it) }
//            .border(2.dp, Color.Magenta)
    ) {
//        AllItemsOnBattle(levelModel)
        Decorations(levelModel)
        Towers(levelModel)
        Archers(levelModel)
        Warriors(levelModel)
        GoblinFire(levelModel)
        GoblinTnt(levelModel)
        Bullets(levelModel)
    }
}

@Composable
fun GoblinTnt(levelModel: LevelModel) {
    levelModel.goblinsTnt.forEach { goblinTnt ->
        val animateIntOffset = animateIntOffsetAsState(
            IntOffset(goblinTnt.x.toInt(), goblinTnt.y.toInt()),
            animationSpec = tween(
                easing = LinearEasing
            )
        )
        key(goblinTnt.id) {

            Column(
                modifier = Modifier
                    .zIndex(goblinTnt.zIndex.floatValue)
                    .offset { animateIntOffset.value },
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                if (goblinTnt.showLifeIndicator.value) {
                    val offsetX = 0
                    val offsetY = levelModel.screenSize.dpToFloat(8.dp)
                    val modifier = Modifier
                        .width(40.dp)
                        .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
                    Info(goblinTnt, modifier)
                }
                Image(
                    modifier = Modifier
                        .size(goblinTnt.width, goblinTnt.height),
                    painter = goblinTnt.sprite?.getBitmapPainter()
                        ?: painterResource(goblinTnt.assetImage.intValue),
                    contentDescription = stringResource(R.string.enemy),
                    contentScale = ContentScale.FillHeight
                )
            }
        }
    }
}

@Composable
fun GoblinFire(levelModel: LevelModel) {
    levelModel.goblinsFire.forEach { goblinFire ->
        val animateIntOffset = animateIntOffsetAsState(
            IntOffset(goblinFire.x.toInt(), goblinFire.y.toInt()),
            animationSpec = tween(
                easing = LinearEasing
            )
        )
        key(goblinFire.id) {
            Column(
                modifier = Modifier
                    .zIndex(goblinFire.zIndex.floatValue)
                    .offset { animateIntOffset.value },
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                if (goblinFire.showLifeIndicator.value) {
                    val offsetX = 0
                    val offsetY = levelModel.screenSize.dpToFloat(25.dp)
                    val modifier = Modifier
                        .width(40.dp)
                        .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
                    Info(goblinFire, modifier)
                }
                Image(
                    modifier = Modifier
                        .size(goblinFire.width, goblinFire.height),
                    painter = goblinFire.sprite?.getBitmapPainter()
                        ?: painterResource(goblinFire.assetImage.intValue),
                    contentDescription = stringResource(R.string.enemy),
                    contentScale = ContentScale.FillHeight
                )
            }
        }
    }
}

@Composable
fun Towers(levelModel: LevelModel) {
    levelModel.towers.forEach { tower ->
        key(tower.id) {
            Column(
                modifier = Modifier
                    .zIndex(tower.zIndex.floatValue)
                    .offset { IntOffset(tower.x.toInt(), tower.y.toInt()) }
//                    .border(2.dp, Color.Magenta)
                    .onPlaced { levelModel.setSlotsOnPlacedItemInBattle(tower, it) },
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                if (tower.showLifeIndicator.value) {
                    val offsetX = 0
                    val offsetY = -levelModel.screenSize.dpToFloat(5.dp)
                    val modifier = Modifier
                        .width(60.dp)
                        .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
                    Info(tower, modifier)
                }

                Image(
                    modifier = Modifier
                        .size(tower.width, tower.height),
                    painter = tower.sprite?.getBitmapPainter()
                        ?: painterResource(tower.assetImage.intValue),
                    contentDescription = stringResource(R.string.tower),
                    contentScale = ContentScale.FillHeight
                )

                tower.defenseOverlay.value?.let {
                    var offsetX = 0
                    var offsetY = 0

                    when (it) {
                        is Archer -> {
                            offsetX += levelModel.screenSize.dpToFloat(5.dp).toInt()
                            offsetY -= levelModel.screenSize.dpToFloat(100.dp).toInt()
                        }
                    }

                    val modifier = Modifier
                        .size(it.width, it.height)
                        .offset { IntOffset(offsetX, offsetY) }
                    DefenseSlot(it, modifier)
                }
            }
        }
    }
}

@Composable
fun Archers(levelModel: LevelModel) {
    levelModel.archers.forEach { archer ->
        key(archer.id) {
            Column(
                modifier = Modifier
                    .zIndex(archer.zIndex.floatValue)
                    .offset { IntOffset(archer.x.toInt(), archer.y.toInt()) }
//                    .border(2.dp, Color.Magenta)
                    .onPlaced { levelModel.setSlotsOnPlacedItemInBattle(archer, it) },
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                if (archer.showLifeIndicator.value) {
                    val offsetX = -levelModel.screenSize.dpToFloat(8.dp)
                    val offsetY = levelModel.screenSize.dpToFloat(20.dp)
                    val modifier = Modifier
                        .width(40.dp)
                        .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
                    Info(archer, modifier)
                }
                Image(
                    modifier = Modifier
                        .size(archer.width, archer.height),
                    painter = archer.sprite?.getBitmapPainter()
                        ?: painterResource(archer.assetImage.intValue),
                    contentDescription = stringResource(R.string.enemy),
                    contentScale = ContentScale.FillHeight
                )
            }
        }
    }
}

@Composable
fun Warriors(levelModel: LevelModel) {
    levelModel.warriors.forEach { warrior ->
        key(warrior.id) {
            Column(
                modifier = Modifier
                    .zIndex(warrior.zIndex.floatValue)
                    .offset { IntOffset(warrior.x.toInt(), warrior.y.toInt()) }
//                    .border(2.dp, Color.Magenta)
                    .onPlaced { levelModel.setSlotsOnPlacedItemInBattle(warrior, it) },
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                if (warrior.showLifeIndicator.value) {
                    val offsetX = 0
                    val offsetY = levelModel.screenSize.dpToFloat(10.dp)
                    val modifier = Modifier
                        .width(40.dp)
                        .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
                    Info(warrior, modifier)
                }
                Image(
                    modifier = Modifier
                        .size(warrior.width, warrior.height),
                    painter = warrior.sprite?.getBitmapPainter()
                        ?: painterResource(warrior.assetImage.intValue),
                    contentDescription = stringResource(R.string.enemy),
                    contentScale = ContentScale.FillHeight
                )
            }
        }
    }
}

@Composable
fun Bullets(levelModel: LevelModel) {
    levelModel.bullets.forEach { bullet ->
        key(bullet.id) {
            val animateIntOffset = animateIntOffsetAsState(
                targetValue = IntOffset(bullet.x.toInt(), bullet.y.toInt()),

                animationSpec = tween(
                    durationMillis = bullet.speedAttack,
                    easing = LinearEasing
                ),
                finishedListener = { levelModel.onShotEnd(bullet) }
            )
            Image(
                modifier = Modifier
                    .zIndex(bullet.zIndex.floatValue)
                    .size(bullet.width, bullet.height)
                    .offset { animateIntOffset.value }
                    .rotate(bullet.angle.floatValue.toFloat())
//                    .border(2.dp, Color.Magenta),
                ,
                painter = bullet.sprite?.getBitmapPainter()
                    ?: painterResource(bullet.assetImage.intValue),
                contentDescription = stringResource(R.string.archer),
                contentScale = ContentScale.FillBounds
            )
            levelModel.startShotAnimation(bullet)
        }
    }
}

@Composable
fun Decorations(levelModel: LevelModel) {
    levelModel.decors.forEach { decor ->
        key(decor.id) {
            Image(
                modifier = Modifier
                    .zIndex(decor.zIndex.floatValue)
                    .size(decor.width, decor.height)
                    .offset { IntOffset(decor.x.toInt(), decor.y.toInt()) }
//                    .border(2.dp, Color.Magenta)
                    .onPlaced { levelModel.setSlotsOnPlacedItemInBattle(decor, it) },
                painter = decor.sprite?.getBitmapPainter()
                    ?: painterResource(decor.assetImage.intValue),
                contentDescription = stringResource(R.string.warrior),
                contentScale = ContentScale.FillHeight
            )
        }
    }
}

@Composable
fun Info(item: Actor, modifier: Modifier) {
    LinearProgressIndicator(
        modifier = modifier,
        progress = {
            item.lifeProgress.floatValue
        },
        color = Color.Red
    )
}

@Composable
fun DefenseSlot(item: Actor, modifier: Modifier) {
    key(item.id) {
        Image(
            modifier = modifier,
            painter = item.sprite?.getBitmapPainter()
                ?: painterResource(item.assetImage.intValue),
            contentDescription = stringResource(R.string.archer),
            contentScale = ContentScale.FillHeight
        )
    }
}