package com.example.towerdefense.core.sound

import android.content.Context
import android.media.MediaPlayer
import com.example.core.R
import com.example.core.gameConfig.GameConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoundController @Inject constructor(
    @ApplicationContext private val context: Context
) {

    var isRun = false
    var onWebView = false
    var needPlayWarriorReady = false
    var needPlayArcherReady = false
    var needPlayBuildingReady = false

    private lateinit var mainmeny: MediaPlayer
    private lateinit var clickUi: MediaPlayer
    private lateinit var levelTheme: MediaPlayer
    private lateinit var levelThemeTwo: MediaPlayer
    private lateinit var levelThemeTree: MediaPlayer

    private lateinit var asYouWish: MediaPlayer
    private lateinit var moveOut: MediaPlayer
    private lateinit var error: MediaPlayer
    private lateinit var command: MediaPlayer
    private lateinit var ready: MediaPlayer
    private lateinit var myLord: MediaPlayer
    private lateinit var yesWarrior: MediaPlayer
    private lateinit var yesSound: MediaPlayer

    private lateinit var cComplete: MediaPlayer
    private lateinit var complete: MediaPlayer
    private lateinit var olDone: MediaPlayer
    private lateinit var explosion: MediaPlayer
    private lateinit var arrowSound: MediaPlayer
    private lateinit var cutSword: MediaPlayer
    private lateinit var addScore: MediaPlayer


    private lateinit var buildingReady: MediaPlayer
    private lateinit var unitReady: MediaPlayer

    private lateinit var playListLevel: List<MediaPlayer>
    private lateinit var positiveList: List<MediaPlayer>
    private lateinit var positiveListFemale: List<MediaPlayer>

    private lateinit var positiveListBuilding: List<MediaPlayer>
    private lateinit var currentBgSound: MediaPlayer
    private lateinit var destroy: MediaPlayer

    fun createMediaPlayer() {
        isRun = true

        mainmeny = MediaPlayer.create(context, R.raw.main_meny)
        levelTheme = MediaPlayer.create(context, R.raw.action_level_one)
        levelThemeTwo = MediaPlayer.create(context, R.raw.action_level_two)
        levelThemeTree = MediaPlayer.create(context, R.raw.action_level_tree)

        asYouWish = MediaPlayer.create(context, R.raw.asyouwish)
        moveOut = MediaPlayer.create(context, R.raw.moveout)
        error = MediaPlayer.create(context, R.raw.error)
        command = MediaPlayer.create(context, R.raw.byyourcomand)
//        ready = MediaPlayer.create(context, R.raw.iready)
        myLord = MediaPlayer.create(context, R.raw.mylord)
        yesSound = MediaPlayer.create(context, R.raw.yes)
        yesWarrior = MediaPlayer.create(context, R.raw.yeswarior)

        explosion = MediaPlayer.create(context, R.raw.explosion)
        arrowSound = MediaPlayer.create(context, R.raw.arrow_sound)
        cutSword = MediaPlayer.create(context, R.raw.body_cut_sword)

        addScore = MediaPlayer.create(context, R.raw.bonus)

        cComplete = MediaPlayer.create(context, R.raw.buildingplacement)

//        unitReady = MediaPlayer.create(context, R.raw.unitready)
//        buildingReady = MediaPlayer.create(context, R.raw.buildingready)

        positiveList = listOf(asYouWish, moveOut, yesWarrior, command, myLord, yesSound)
        positiveListBuilding = listOf(cComplete)

        setLoopOnLevel()
        playListLevel = listOf(levelTheme, levelThemeTwo, levelThemeTree)
    }

    fun soundMuteOnStop() {
        if (!GameConfig.SOUND_MUTED) {
            currentBgSound.pause()
        }
    }

    fun soundMuteOnRestart() {

        if (!GameConfig.SOUND_MUTED && !onWebView) {
            currentBgSound.start()
        }
    }

    fun soundMute() {
        GameConfig.SOUND_MUTED = !GameConfig.SOUND_MUTED

        if (GameConfig.SOUND_MUTED) {
            currentBgSound.pause()
        } else {
            currentBgSound.start()
        }
    }

    fun playMainTheme() {

        playListLevel.forEach {
            if (it.isPlaying) {
                it.stop()
                it.prepare()
            }
        }
        mainmeny.isLooping = true
        currentBgSound = mainmeny
        if (!GameConfig.SOUND_MUTED && !onWebView) {
            mainmeny.setVolume(0.5f, 0.5f)
            mainmeny.start()
        }
    }

    fun playLevelTheme() {

        if (mainmeny.isPlaying) {
            mainmeny.pause()
        }
        currentBgSound = playListLevel.random()

        if (!GameConfig.SOUND_MUTED) {
            currentBgSound.setVolume(0.5f, 0.5f)
            currentBgSound.start()
        }
    }

    private fun setLoopOnLevel() {

        levelTheme.setOnCompletionListener {
            currentBgSound = levelThemeTwo
            currentBgSound.setVolume(0.5f, 0.5f)
            levelThemeTwo.start()
        }

        levelThemeTwo.setOnCompletionListener {
            currentBgSound = levelThemeTree
            currentBgSound.setVolume(0.5f, 0.5f)
            levelThemeTree.start()
        }

        levelThemeTree.setOnCompletionListener {
            currentBgSound = levelTheme
            currentBgSound.setVolume(0.5f, 0.5f)
            levelTheme.start()
        }
    }

    fun destroy() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        destroy = MediaPlayer.create(context, R.raw.destroy)
        destroy.setVolume(1.2f, 1.2f)
        destroy.start()
    }

    fun clickUi() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        clickUi = MediaPlayer.create(context, R.raw.ui_click)
        clickUi.setVolume(1.7f, 1.7f)
        clickUi.start()
    }

    fun explosion() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        explosion.setVolume(3f, 3f)
        explosion.start()
    }

    fun addScore() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        addScore.setVolume(0.6f, 0.6f)
        addScore.start()
    }

    fun archerReady() {
        if (GameConfig.SOUND_MUTED || !needPlayArcherReady) {
            return
        }
        unitReady.setVolume(0.6f, 0.6f)
        unitReady.start()
        needPlayArcherReady = false
    }

    fun warriorReady() {
        if (GameConfig.SOUND_MUTED || !needPlayWarriorReady) {
            return
        }
        unitReady.setVolume(0.6f, 0.6f)
        unitReady.start()
        needPlayWarriorReady = false
    }

    fun buildingReady() {
        if (GameConfig.SOUND_MUTED || !needPlayBuildingReady) {
            return
        }
        buildingReady.setVolume(0.6f, 0.6f)
        buildingReady.start()
        needPlayBuildingReady = false
    }

    fun cutSword() {
        if (true) {
            return
        }
        cutSword.setVolume(0.5f, 0.5f)
        cutSword.start()
    }

    fun arrowSound() {
        if (true) {
            return
        }
        arrowSound.setVolume(0.5f, 0.5f)
        arrowSound.start()
    }

    fun seyPositive() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        val seyPositive = positiveList.random()
        seyPositive.setVolume(0.8f, 0.8f)
        seyPositive.start()
    }

//    fun seyPositiveFemale() {
//        if (GameConfig.SOUND_MUTED) {
//            return
//        }
//        val seyPositive = positiveListFemale.random()
//        seyPositive.setVolume(1f, 1f)
//        seyPositive.start()
//    }

    fun seyPositiveBuilding() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        val seyPositive = positiveListBuilding.random()
        seyPositive.setVolume(0.7f, 0.7f)
        seyPositive.start()
    }

    fun seyNever() {
        if (GameConfig.SOUND_MUTED) {
            return
        }
        error.setVolume(2f, 2f)
        error.start()
    }
}