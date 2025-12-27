package com.example.levels_game.supportView

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.levels_game.models.LevelModel
import com.example.towerdefense.objects.Actor

@Composable
fun Item(
    levelModel: LevelModel,
    person: Actor,
    nameItem: String = "",
    dragWith: Dp,
    dragHeight: Dp,
    dragYOffset: Dp = 0.dp
) {
    Box(
        Modifier
            .zIndex(person.zIndex.floatValue)
            .offset { IntOffset(person.x.toInt(), person.y.toInt()) }
//            .border(2.dp, Color.Magenta)
            .onPlaced { levelModel.onPlacedItemInCastle(it, person) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(dragWith, dragHeight)
                .offset(y = dragYOffset)
//                .border(2.dp, Color.Magenta)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { levelModel.onDragStart(person) },
                        onDrag = { _, dragAmount ->
                            levelModel.onDrag(dragAmount, person)
                        },
                        onDragEnd = { levelModel.onDragEnd(person) },
                        onDragCancel = { },
                    )
                },
        )
        Image(
            modifier = Modifier.size(person.width, person.height)
//                .border(2.dp, Color.Magenta)
            ,
            colorFilter = if (person.needTint.value) {
                 ColorFilter.lighting(Color.Gray, Color.Unspecified)
            } else {
                null
            },
            painter = person.sprite?.getBitmapPainter()
                ?: painterResource(person.assetImage.intValue),
            contentDescription = nameItem,
            contentScale = ContentScale.FillHeight
        )
    }
}