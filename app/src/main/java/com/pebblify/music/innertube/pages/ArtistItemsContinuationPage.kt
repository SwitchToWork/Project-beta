package com.pebblify.music.innertube.pages

import com.pebblify.music.innertube.models.YTItem

data class ArtistItemsContinuationPage(
    val items: List<YTItem>,
    val continuation: String?,
)
