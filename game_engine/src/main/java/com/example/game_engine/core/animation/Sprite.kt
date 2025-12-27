package com.example.game_engine.core.animation

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Sprite(
    var nameSprite: String = "",
    var frames: List<Frame>,

    var meta: Meta,
    var imageSheet: ImageBitmap,
    var isRun: Boolean = false,
    var isPause: Boolean = false,
    var keepActive: Boolean = false,
    var isLoop: Boolean = false,
    var onChangeAnimation: Boolean = false,
    var currentFrame: Frame = frames.first(),
    var nameAnim: String = "",

    private
    val xSrcOffset: MutableIntState = mutableIntStateOf(0),
    private val ySrcOffset: MutableIntState = mutableIntStateOf(0),
    private val widthSize: MutableIntState = mutableIntStateOf(0),
    private val heightSize: MutableIntState = mutableIntStateOf(0),

    var job: Job? = null,

    private var framesAnimation: List<Frame> = listOf(),
    private var delayFrame: Long = 0L,

    private var onStartAnimationCallback: () -> Unit = {},
    private var onFrameChangedCallback: () -> Unit = {},
    private var onEndAnimationCallback: () -> Unit = {},
    private var onChangeAnimationCallback: () -> Unit = {},
    private var onStartOneAnimationCallback: () -> Unit = {},
) {

    fun getBitmapPainter(): BitmapPainter {
        onFrameChange()
        val painter = BitmapPainter(
            image = imageSheet,
            srcOffset = IntOffset(
                x = xSrcOffset.intValue,
                y = ySrcOffset.intValue
            ),
            srcSize = IntSize(
                width = widthSize.intValue,
                height = heightSize.intValue
            )
        )
        return painter
    }

    fun runAnimation(
        animationName: String,
        loop: Boolean = false,
        speedCorrect: Double = 1.0,
        onStartAnimationCallback: () -> Unit = this.onStartAnimationCallback,
        onFrameChangedCallback: () -> Unit = this.onFrameChangedCallback,
        onEndAnimationCallback: () -> Unit = this.onEndAnimationCallback,
        onStartOneAnimationCallback: () -> Unit = this.onStartOneAnimationCallback,
    ) {
        this.onStartAnimationCallback = onStartAnimationCallback
        this.onFrameChangedCallback = onFrameChangedCallback
        this.onEndAnimationCallback = onEndAnimationCallback
        this.onStartOneAnimationCallback = onStartOneAnimationCallback

        if (!isRun) {
            setAnimationOptions(animationName, speedCorrect)?.let {
                isRun = true
                loopAnimation()
            }
        } else {
            nameAnim = animationName
            onChangeAnimation = true
            onChangeAnimationCallback = {
                setAnimationOptions(animationName, speedCorrect)?.let {
                }
                onChangeAnimationCallback = {}
                onChangeAnimation = false
            }
        }
        continuePlay(loop)
    }

    private fun setAnimationOptions(animationName: String, speedCorrect: Double): FrameTag? {
        val currentAnimation = meta.frameTags.find { it.name == animationName }

        currentAnimation?.let {
            val startIndex = currentAnimation.from
            val endIndex = currentAnimation.to + 1
            framesAnimation = frames.subList(startIndex, endIndex)
            delayFrame = getDelayFrame(speedCorrect)
        }
        return currentAnimation
    }

    fun resetCallbacks() {
        this.onStartAnimationCallback = { }
        this.onFrameChangedCallback = { }
        this.onEndAnimationCallback = { }
    }

    private fun getDelayFrame(speedCorrect: Double): Long {
        val currentDelay = frames.first().duration
        val result = (currentDelay / speedCorrect).toLong()
        return result
    }

    private fun loopAnimation() {
        job = CoroutineScope(Dispatchers.IO).launch {

            while (isRun) {
                onStartOneAnimationCallback()
                onChangeAnimationCallback()
                playOneAnimation()
                onRepeat()
            }
        }
    }

    private suspend fun playOneAnimation() {
        framesAnimation.forEach { frame ->
            if (!onChangeAnimation) {

                currentFrame = frame

                withContext(Dispatchers.Main) {
                    onFrameChange()
                }
                onFrameChangedCallback()
                delay(delayFrame)
            }
        }
    }

    private fun onFrameChange() {
        xSrcOffset.intValue = currentFrame.frame.x
        ySrcOffset.intValue = currentFrame.frame.y
        widthSize.intValue = currentFrame.frame.w
        heightSize.intValue = currentFrame.frame.h
    }

    private suspend fun onRepeat() {
        if (isLoop) {
            onEndAnimationCallback()
            onPause()
        } else {
            onStop()
        }
    }

    private suspend fun onStop() {
        if (keepActive) {
            if (!onChangeAnimation) {
                pause()
            }
            onEndAnimationCallback()
            onPause()
        } else {
            if (!onChangeAnimation) {
                stopAnimation()
            }
        }
    }

    private suspend fun onPause() {
        while (isPause && isRun) {
            delay(500)
        }
    }

    fun stopAnimation() {
        isRun = false
        isPause = false
        job?.cancel()
        job?.invokeOnCompletion {
            onEndAnimationCallback()
        }
    }

    fun pause() {
        isPause = true
    }

    fun continuePlay(loop: Boolean) {
        onStartAnimationCallback()
        isPause = false
        isLoop = loop
    }

    fun clear() {
        isPause = false
        isPause = false
        isLoop = false
    }
}