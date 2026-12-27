package com.pebblify.music.innertube.pages

import com.pebblify.music.innertube.models.SongItem

data class PlaylistContinuationPage(
    val songs: List<SongItem>,
    val continuation: String?,
)
