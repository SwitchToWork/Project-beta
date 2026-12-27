package com.pebblify.music.player.audio

internal fun shouldHandleAudioFocus(playDuringCalls: Boolean): Boolean = !playDuringCalls
