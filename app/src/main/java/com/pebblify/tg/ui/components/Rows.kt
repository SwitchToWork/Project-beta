package com.pebblify.tg.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pebblify.tg.dl.DownloadItem
import com.pebblify.tg.dl.DownloadState
import com.pebblify.tg.tg.ChatItem
import com.pebblify.tg.tg.FileItem
import com.pebblify.tg.ui.theme.pebble
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun Avatar(
    title: String,
    size: Dp = 48.dp,
) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(pebble.soft),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?",
            style = MaterialTheme.typography.titleLarge,
            color = pebble.accent,
        )
    }
}

@Composable
fun ChatRow(
    chat: ChatItem,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .pressScale(interaction)
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = onClick,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Avatar(chat.title)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chat.title,
                style = MaterialTheme.typography.titleMedium,
                color = pebble.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOf(chat.kind, formatDate(chat.lastDate)).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = pebble.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (chat.unread > 0) {
            Box(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pebble.accent)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = chat.unread.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = pebble.onAccent,
                )
            }
        }
    }
}

@Composable
fun FileRow(
    file: FileItem,
    download: DownloadItem?,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .pressScale(interaction)
                .clip(RoundedCornerShape(18.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = onDownload,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(pebble.panel),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.InsertDriveFile, contentDescription = null, tint = pebble.muted)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = file.name,
                style = MaterialTheme.typography.titleMedium,
                color = pebble.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOf(formatSize(file.size), formatDate(file.date)).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = pebble.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        when {
            download == null ->
                IconButton(onClick = onDownload) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = pebble.accent)
                }

            download.state == DownloadState.Done ->
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = pebble.accent)

            download.state == DownloadState.Failed ->
                IconButton(onClick = onDownload) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = pebble.danger)
                }

            else -> {
                val progress =
                    if (download.size > 0) (download.downloaded.toFloat() / download.size).coerceIn(0f, 1f) else 0f
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(30.dp),
                        strokeWidth = 3.dp,
                        color = pebble.accent,
                        trackColor = pebble.hair,
                    )
                    IconButton(onClick = onCancel, modifier = Modifier.size(30.dp)) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = null,
                            tint = pebble.muted,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadRow(
    item: DownloadItem,
    onCancel: () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        color = pebble.card,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = pebble.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                when (item.state) {
                    DownloadState.Done ->
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = pebble.accent,
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onOpen).padding(8.dp),
                        )

                    DownloadState.Failed ->
                        IconButton(onClick = onRemove) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = pebble.muted)
                        }

                    else ->
                        IconButton(onClick = onCancel) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = pebble.muted)
                        }
                }
            }
            val active = item.state != DownloadState.Done && item.state != DownloadState.Failed
            if (active) {
                val progress = if (item.size > 0) (item.downloaded.toFloat() / item.size).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = pebble.accent,
                    trackColor = pebble.hair,
                )
                Text(
                    text = "${formatSize(item.downloaded)} of ${formatSize(item.size)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = pebble.muted,
                )
            } else {
                Text(
                    text = formatSize(item.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = pebble.muted,
                )
            }
        }
    }
}

/** A pill text field: the card fill, no underline, rounded ends. */
@Composable
fun PebbleField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    onIme: () -> Unit = {},
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(50),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onIme() }, onGo = { onIme() }, onSend = { onIme() }),
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = pebble.card,
                unfocusedContainerColor = pebble.card,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = pebble.ink,
                unfocusedTextColor = pebble.ink,
            ),
    )
}

fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "—"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> "%.1f GB".format(gb)
        mb >= 1 -> "%.1f MB".format(mb)
        else -> "%.0f KB".format(kb.coerceAtLeast(1.0))
    }
}

fun formatDate(epochSeconds: Int): String {
    if (epochSeconds <= 0) return ""
    val date =
        Instant.ofEpochSecond(epochSeconds.toLong())
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> DateTimeFormatter.ofPattern("d MMM yyyy").format(date)
    }
}
