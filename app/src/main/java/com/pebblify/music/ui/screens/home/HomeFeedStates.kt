package com.pebblify.music.ui.screens.home

import com.pebblify.music.ui.pebble.PebblifyIcons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pebblify.music.R
import com.pebblify.music.ui.components.shared.PebbleEmptyState

@Composable
internal fun HomeFeedDisabledState(modifier: Modifier = Modifier) {
    PebbleEmptyState(
        title = stringResource(R.string.content_settings_home_feed_disabled_title),
        subtitle = stringResource(R.string.content_settings_home_feed_disabled_body),
        icon = PebblifyIcons.Tv,
        modifier = modifier,
    )
}
