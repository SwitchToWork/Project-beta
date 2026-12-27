package com.pebblify.music.discord

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DiscordFossIsolationTest {
    @Test
    fun `foss classpath excludes functional Discord implementation`() {
        val forbiddenClasses = listOf(
            "com.pebblify.music.discord.DiscordTokenStore",
            "com.pebblify.music.discord.DiscordAuthTokens",
            "com.pebblify.music.discord.DiscordPlaybackSource",
            "com.pebblify.music.discord.DiscordPresenceCoordinator",
            "com.pebblify.music.discord.KizzyDiscordPresenceTransport",
            "com.pebblify.music.discord.KizzyGatewayProtocol",
        )

        forbiddenClasses.forEach { className ->
            assertThat(runCatching { Class.forName(className) }.isFailure).isTrue()
        }
    }

    @Test
    fun `foss runtime reports Discord unavailable`() {
        assertThat(DiscordPresenceRuntime.settingsState.value.isAvailable).isFalse()
        assertThat(DiscordPresenceRuntime.settingsState.value.isEnabled).isFalse()
        assertThat(DiscordPresenceRuntime.settingsState.value.summary)
            .isEqualTo(DiscordSettingsSummary.UNAVAILABLE)
    }
}
