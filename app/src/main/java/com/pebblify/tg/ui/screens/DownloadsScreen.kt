package com.pebblify.tg.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pebblify.tg.R
import com.pebblify.tg.dl.DownloadItem
import com.pebblify.tg.dl.DownloadManager
import com.pebblify.tg.ui.components.DownloadRow
import com.pebblify.tg.ui.theme.pebble

@Composable
fun DownloadsScreen() {
    val items by DownloadManager.items.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header") {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = stringResource(R.string.downloads),
                    style = MaterialTheme.typography.headlineLarge,
                    color = pebble.ink,
                )
                Text(
                    text = stringResource(R.string.downloaded_to),
                    style = MaterialTheme.typography.bodyMedium,
                    color = pebble.muted,
                )
            }
        }

        if (items.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.downloads_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = pebble.muted,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        } else {
            items(items, key = { it.fileId }) { item ->
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    DownloadRow(
                        item = item,
                        onCancel = { DownloadManager.cancel(item.fileId) },
                        onOpen = { openFile(context, item) },
                        onRemove = { DownloadManager.remove(item.fileId) },
                    )
                }
            }
        }
    }
}

private fun openFile(context: Context, item: DownloadItem) {
    val uri = item.savedUri ?: return
    val intent =
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(uri), item.mime.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    runCatching { context.startActivity(intent) }
}
