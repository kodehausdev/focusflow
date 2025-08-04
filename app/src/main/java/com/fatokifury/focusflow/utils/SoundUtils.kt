package com.fatokifury.focusflow.utils

import android.content.Context
import android.media.MediaPlayer
import com.fatokifury.focusflow.R

fun playDingSound(context: Context) {
    val mediaPlayer = MediaPlayer.create(context, R.raw.ding)
    mediaPlayer?.start()
}
