package com.example.game_engine.core.animation

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpriteAnimation @Inject constructor(
    @ApplicationContext val context: Context
) {

    private val spriteFileNames =
        listOf(
            "torch_red.json",
            "archer_purlple.json",
            "warrior_red.json",
            "tree.json",
            "tnt_purple.json",
            "explosions.json"
        )

    private var animations = mutableListOf<Sprite>()

    private val gson = Gson()

    fun setAnimationOnGame() {
        spriteFileNames.forEach { nameSprite ->
            val jsonString = getJsonDataFromAsset(context, nameSprite)
            jsonString?.let { nameSpriteString ->
                val sprite = unparseJson(nameSpriteString)
                val bitmap = getImageFromAsset(context, sprite.meta.image)

                bitmap?.let {
                    sprite.imageSheet = it.asImageBitmap()
                    sprite.nameSprite = nameSprite
                    sprite.currentFrame = sprite.frames.first()
                    println()
                }

                animations.add(sprite)
            }
        }
    }

    private fun getImageFromAsset(context: Context, fileName: String): Bitmap? {
        val bitmap: Bitmap?
        try {

            val stream = context.assets.open(fileName)
            bitmap = BitmapFactory.decodeStream(stream);
            println()
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            return null
        }
        return bitmap
    }

    private fun getJsonDataFromAsset(context: Context, fileName: String): String? {
        val jsonString: String
        try {
            jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            return null
        }
        return jsonString
    }

    private fun unparseJson(jsonString: String): Sprite {
        return gson.fromJson(jsonString, Sprite::class.java)
    }

    fun getSprite(spriteName: String): Sprite? {
        var newSprite: Sprite? = null

        val currentAnimation = animations.find { it.nameSprite == spriteName }

        currentAnimation?.let {
            newSprite = Sprite(
                nameSprite = currentAnimation.nameSprite,
                frames = currentAnimation.frames,
                meta = currentAnimation.meta,
                imageSheet = currentAnimation.imageSheet,
                isRun = false,
                currentFrame = currentAnimation.frames.first(),
            )
        }

        return newSprite
    }
}