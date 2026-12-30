package com.pebblify.tg.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pebblify.tg.BuildConfig
import com.pebblify.tg.R
import com.pebblify.tg.core.SettingsStore
import com.pebblify.tg.tg.UserItem
import com.pebblify.tg.ui.components.Avatar
import com.pebblify.tg.ui.theme.pebble

/** The You tab: the account, the theme and the app itself. */
@Composable
fun YouScreen(
    me: UserItem?,
    theme: String,
    onSetTheme: (String) -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.tab_you),
            style = MaterialTheme.typography.headlineLarge,
            color = pebble.ink,
        )

        Surface(color = pebble.card, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Avatar(title = me?.name.orEmpty(), size = 52.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = me?.name ?: stringResource(R.string.you_signed_in),
                        style = MaterialTheme.typography.titleLarge,
                        color = pebble.ink,
                    )
                    Text(
                        text = me?.phone.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = pebble.muted,
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleLarge,
            color = pebble.ink,
        )
        ThemeRow(stringResource(R.string.theme_system), SettingsStore.THEME_SYSTEM, theme, onSetTheme)
        ThemeRow(stringResource(R.string.theme_light), SettingsStore.THEME_LIGHT, theme, onSetTheme)
        ThemeRow(stringResource(R.string.theme_dark), SettingsStore.THEME_DARK, theme, onSetTheme)

        Text(
            text = stringResource(R.string.about),
            style = MaterialTheme.typography.titleLarge,
            color = pebble.ink,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.bodyMedium,
            color = pebble.muted,
        )

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
        ) {
            Text(stringResource(R.string.sign_out))
        }
    }
}

@Composable
private fun ThemeRow(
    label: String,
    value: String,
    selected: String,
    onSetTheme: (String) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onSetTheme(value) }
                .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = value == selected, onClick = { onSetTheme(value) })
        Text(label, style = MaterialTheme.typography.titleMedium, color = pebble.ink)
    }
}
