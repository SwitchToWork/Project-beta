package com.pebblify.tg.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pebblify.tg.R
import com.pebblify.tg.ui.theme.pebble

/** The three places the app has: the chats, the downloads and you. */
enum class PebbleTab(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Chats(R.string.tab_chats, Icons.Rounded.Chat),
    Downloads(R.string.tab_downloads, Icons.Rounded.Download),
    You(R.string.tab_you, Icons.Rounded.Person),
}

/**
 * The floating pill bar at the bottom: the open tab is a soft pill with its name, the others are
 * icons. Every target is at least 48dp tall, so the whole bar is reachable with a thumb.
 */
@Composable
fun PebbleBottomBar(
    selected: PebbleTab,
    onSelect: (PebbleTab) -> Unit,
) {
    Surface(
        color = pebble.card,
        shape = RoundedCornerShape(30.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PebbleTab.entries.forEach { tab ->
                val active = tab == selected
                val tint by
                    animateColorAsState(
                        targetValue = if (active) pebble.accent else pebble.muted,
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
                        label = "tabTint",
                    )
                val background by
                    animateColorAsState(
                        targetValue = if (active) pebble.soft else Color.Transparent,
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
                        label = "tabBackground",
                    )
                val interaction = remember { MutableInteractionSource() }
                Row(
                    modifier =
                        Modifier
                            .pressScale(interaction)
                            .clip(RoundedCornerShape(50))
                            .background(background)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = { onSelect(tab) },
                            )
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = if (active) 18.dp else 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = stringResource(tab.labelRes),
                        tint = tint,
                    )
                    if (active) {
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = tint,
                        )
                    }
                }
            }
        }
    }
}
