package com.pebblify.tg.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pebblify.tg.R
import com.pebblify.tg.dl.DownloadManager
import com.pebblify.tg.tg.FileItem
import com.pebblify.tg.tg.Td
import com.pebblify.tg.ui.components.FileRow
import com.pebblify.tg.ui.theme.pebble

private sealed interface FilesState {
    data object Loading : FilesState

    data class Ready(val files: List<FileItem>) : FilesState

    data class Failed(val message: String) : FilesState
}

/** One chat's documents, with a Download-all button pinned to the bottom. */
@Composable
fun ChatFilesScreen(
    chatId: Long,
    title: String,
    onBack: () -> Unit,
) {
    var state by remember { mutableStateOf<FilesState>(FilesState.Loading) }
    var attempt by remember { mutableIntStateOf(0) }
    val downloads by DownloadManager.items.collectAsStateWithLifecycle()

    LaunchedEffect(chatId, attempt) {
        state = FilesState.Loading
        state =
            runCatching { Td.chatFiles(chatId) }
                .fold(
                    onSuccess = { FilesState.Ready(it) },
                    onFailure = { FilesState.Failed(it.message ?: "Could not load files") },
                )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = pebble.ink,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = pebble.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        when (val current = state) {
            is FilesState.Loading ->
                Column(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(color = pebble.accent)
                }

            is FilesState.Failed ->
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(current.message, style = MaterialTheme.typography.bodyMedium, color = pebble.muted)
                    TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.retry)) }
                }

            is FilesState.Ready -> {
                if (current.files.isEmpty()) {
                    Text(
                        text = stringResource(R.string.files_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = pebble.muted,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 12.dp),
                    ) {
                        items(current.files, key = { it.fileId }) { file ->
                            FileRow(
                                file = file,
                                download = downloads.firstOrNull { it.fileId == file.fileId },
                                onDownload = { DownloadManager.start(file) },
                                onCancel = { DownloadManager.cancel(file.fileId) },
                            )
                        }
                    }
                    Button(
                        onClick = { current.files.forEach { DownloadManager.start(it) } },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(stringResource(R.string.download_all))
                    }
                }
            }
        }
    }
}
