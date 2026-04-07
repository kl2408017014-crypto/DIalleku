package com.example.dialleku

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

object SoundManager {
    private var soundPool: SoundPool? = null
    private var mediaPlayer: MediaPlayer? = null
    
    private var soundPop: Int = 0
    private var soundCorrect: Int = 0
    private var soundWrong: Int = 0
    private var soundLevelUp: Int = 0
    private var soundDefeat: Int = 0
    private var soundReward: Int = 0

    private var currentBgmResId: Int = -1
    private var isMuted: Boolean = false // ✅ Track mute state

    fun init(context: Context) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attrs)
            .build()

        // Load SFX (Short Sounds)
        soundPop = soundPool?.load(context, R.raw.pop, 1) ?: 0
        soundCorrect = soundPool?.load(context, R.raw.scorect, 1) ?: 0
        soundWrong = soundPool?.load(context, R.raw.swrong, 1) ?: 0
        soundLevelUp = soundPool?.load(context, R.raw.level_up, 1) ?: 0
        soundDefeat = soundPool?.load(context, R.raw.defeats, 1) ?: 0
        soundReward = soundPool?.load(context, R.raw.reward1, 1) ?: 0
        
        // Initialize mute state from preferences
        val pm = ProgressManager(context)
        isMuted = !pm.isSoundEnabled()
    }

    fun setMute(mute: Boolean) {
        isMuted = mute
        if (isMuted) {
            stopBGM()
        }
    }

    // --- SFX Functions ---
    fun playPop() = if (!isMuted) soundPool?.play(soundPop, 1f, 1f, 0, 0, 1f) else null
    fun playCorrect() = if (!isMuted) soundPool?.play(soundCorrect, 1f, 1f, 0, 0, 1f) else null
    fun playWrong() = if (!isMuted) soundPool?.play(soundWrong, 1f, 1f, 0, 0, 1f) else null
    fun playLevelUp() = if (!isMuted) soundPool?.play(soundLevelUp, 1f, 1f, 0, 0, 1f) else null
    fun playDefeat() = if (!isMuted) soundPool?.play(soundDefeat, 1f, 1f, 0, 0, 1f) else null
    fun playReward() = if (!isMuted) soundPool?.play(soundReward, 1f, 1f, 0, 0, 1f) else null

    // --- BGM Functions ---
    fun playBGM(context: Context, resId: Int, loop: Boolean = true) {
        if (isMuted) return // ✅ Don't play if muted
        if (currentBgmResId == resId && mediaPlayer?.isPlaying == true) return

        stopBGM()
        mediaPlayer = MediaPlayer.create(context.applicationContext, resId)
        mediaPlayer?.isLooping = loop
        mediaPlayer?.setVolume(0.4f, 0.4f) 
        mediaPlayer?.start()
        currentBgmResId = resId
    }

    fun stopBGM() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        currentBgmResId = -1
    }
}
