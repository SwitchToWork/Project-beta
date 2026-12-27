package com.pebblify.music.innertube.models.body

import com.pebblify.music.innertube.models.Context
import kotlinx.serialization.Serializable

@Serializable
data class ReelBody(
    val context: Context,
    val sequenceParams: String,
)
