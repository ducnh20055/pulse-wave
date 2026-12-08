package com.example.pulsewave.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue

class LyricSpeedState {
    var lyricSpeed by mutableFloatStateOf(1.0f)
        private set

    var lyricOffsetMs by mutableLongStateOf(0L)
        private set

    fun setSpeed(speed: Float) {
        lyricSpeed = speed.coerceIn(0.75f, 1.25f)
    }

    fun setOffset(offsetMs: Long) {
        lyricOffsetMs = offsetMs.coerceIn(-5000L, 5000L)
    }

    fun increaseSpeed() {
        setSpeed(lyricSpeed + 0.05f)
    }

    fun decreaseSpeed() {
        setSpeed(lyricSpeed - 0.05f)
    }

    fun reset() {
        lyricSpeed = 1.0f
        lyricOffsetMs = 0L
    }

    fun calculateEffectiveTime(currentPositionMs: Long): Long {
        return ((currentPositionMs * lyricSpeed).toLong() + lyricOffsetMs).coerceAtLeast(0L)
    }

    fun calculatePlayerSeekTime(targetLyricTimeMillis: Long): Long {
        return (((targetLyricTimeMillis - lyricOffsetMs).coerceAtLeast(0L)) / lyricSpeed).toLong()
    }
}
