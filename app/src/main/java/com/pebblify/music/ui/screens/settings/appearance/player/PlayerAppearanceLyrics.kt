package com.pebblify.music.ui.screens.settings.appearance.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.pebblify.music.R
import com.pebblify.music.data.local.LyricsAnimationStyle
import com.pebblify.music.data.local.LyricsBackgroundStyle
import com.pebblify.music.data.local.LyricsGlow
import com.pebblify.music.ui.components.musicplayer.lyrics.LyricsAlignments
import com.pebblify.music.ui.components.musicplayer.lyrics.lyricsAlignmentLabel
import com.pebblify.music.ui.components.musicplayer.lyrics.lyricsAnimationLabel
import com.pebblify.music.ui.components.musicplayer.lyrics.lyricsBackgroundLabel
import com.pebblify.music.ui.components.musicplayer.lyrics.lyricsGlowLabel
import com.pebblify.music.ui.components.settings.SettingsListScope
import com.pebblify.music.ui.components.settings.switch
import com.pebblify.music.ui.components.settings.toggleGroup
import com.pebblify.music.ui.components.shared.PebbleToggleOption
import com.pebblify.music.ui.screens.settings.index.PlayerAppearanceIndex

/** The choices the lyrics group offers, resolved once per screen. */
@Immutable
internal class LyricsLookOptions(
    val animation: List<PebbleToggleOption<LyricsAnimationStyle>>,
    val glow: List<PebbleToggleOption<LyricsGlow>>,
    val background: List<PebbleToggleOption<LyricsBackgroundStyle>>,
    val alignment: List<PebbleToggleOption<String>>,
)

@Composable
internal fun rememberLyricsLookOptions(): LyricsLookOptions =
    LyricsLookOptions(
        animation = LyricsAnimationStyle.entries.map { PebbleToggleOption(it, stringResource(lyricsAnimationLabel(it))) },
        glow = LyricsGlow.entries.map { PebbleToggleOption(it, stringResource(lyricsGlowLabel(it))) },
        background = LyricsBackgroundStyle.entries.map { PebbleToggleOption(it, stringResource(lyricsBackgroundLabel(it))) },
        alignment = LyricsAlignments.map { PebbleToggleOption(it, stringResource(lyricsAlignmentLabel(it))) },
    )

/** How synced lyrics look and move, beside the music player's other looks. */
internal fun SettingsListScope.lyricsLookGroup(
    viewModel: PlayerAppearanceViewModel,
    options: LyricsLookOptions,
) = group(key = "player_appearance.lyrics", header = R.string.settings_section_lyrics) {
    toggleGroup(
        PlayerAppearanceIndex.lyricsAnimation,
        options.animation,
        viewModel.lyricsAnimationStyle,
        viewModel::setLyricsAnimationStyle,
    )
    toggleGroup(PlayerAppearanceIndex.lyricsGlow, options.glow, viewModel.lyricsGlow, viewModel::setLyricsGlow)
    switch(PlayerAppearanceIndex.lyricsBlurOtherLines, viewModel.lyricsBlurOtherLines, viewModel::setLyricsBlurOtherLines)
    toggleGroup(PlayerAppearanceIndex.lyricsBackground, options.background, viewModel.lyricsBackground, viewModel::setLyricsBackground)
    toggleGroup(PlayerAppearanceIndex.lyricsAlignment, options.alignment, viewModel.lyricsTextAlign, viewModel::setLyricsTextAlign)
}
