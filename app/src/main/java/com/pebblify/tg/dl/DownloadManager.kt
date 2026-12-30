package com.pebblify.tg.dl

import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.pebblify.tg.core.AppContext
import com.pebblify.tg.tg.FileItem
import com.pebblify.tg.tg.Td
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import java.io.File

enum class DownloadState { Queued, Downloading, Saving, Done, Failed }

data class DownloadItem(
    val fileId: Int,
    val chatId: Long,
    val messageId: Long,
    val name: String,
    val size: Long,
    val mime: String,
    val downloaded: Long = 0,
    val state: DownloadState = DownloadState.Queued,
    val savedUri: String? = null,
)

/**
 * The download queue: what the user asked for, how far each file is, and where it landed.
 *
 * TDLib does the transfer. It reports progress on every UpdateFile, and this object copies the
 * finished file out of TDLib's cache into the phone's Downloads folder (Download/PebbleTG).
 */
object DownloadManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _items = MutableStateFlow<List<DownloadItem>>(emptyList())
    val items: StateFlow<List<DownloadItem>> = _items.asStateFlow()

    fun start(file: FileItem) {
        val existing = _items.value.firstOrNull { it.fileId == file.fileId }
        if (existing != null && existing.state != DownloadState.Failed) return
        _items.update { list ->
            list.filter { it.fileId != file.fileId } +
                DownloadItem(
                    fileId = file.fileId,
                    chatId = file.chatId,
                    messageId = file.messageId,
                    name = file.name,
                    size = file.size,
                    mime = file.mime,
                )
        }
        scope.launch { Td.download(file.fileId) }
        DownloadService.start(AppContext.app)
    }

    fun cancel(fileId: Int) {
        scope.launch { Td.cancelDownload(fileId) }
        _items.update { list -> list.filter { it.fileId != fileId } }
    }

    fun remove(fileId: Int) {
        _items.update { list -> list.filter { it.fileId != fileId } }
    }

    fun onFileUpdate(file: TdApi.File) {
        val local = file.local ?: return
        val item = _items.value.firstOrNull { it.fileId == file.id } ?: return

        if (local.isDownloadingCompleted) {
            if (item.state == DownloadState.Done || item.state == DownloadState.Saving) return
            _items.update { list ->
                list.map {
                    if (it.fileId == file.id) it.copy(downloaded = file.size, state = DownloadState.Saving) else it
                }
            }
            val name = item.name
            val path = local.path
            scope.launch {
                val saved = runCatching { saveToDownloads(name, path) }.getOrNull()
                _items.update { list ->
                    list.map {
                        if (it.fileId == file.id) {
                            it.copy(
                                state = if (saved != null) DownloadState.Done else DownloadState.Failed,
                                savedUri = saved,
                            )
                        } else {
                            it
                        }
                    }
                }
            }
        } else {
            _items.update { list ->
                list.map {
                    if (it.fileId == file.id) {
                        it.copy(
                            downloaded = local.downloadedSize,
                            state =
                                if (local.isDownloadingActive) DownloadState.Downloading else DownloadState.Queued,
                        )
                    } else {
                        it
                    }
                }
            }
        }
    }

    fun onTotals(update: TdApi.UpdateFileDownloads) {
        // Totals arrive too; the per-file updates are what the rows show.
    }

    private fun saveToDownloads(name: String, sourcePath: String): String? {
        val context = AppContext.app
        val source = File(sourcePath)
        if (!source.exists()) return null
        val safeName = name.substringAfterLast('/').ifBlank { "file_${System.currentTimeMillis()}" }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values =
                ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                    put(MediaStore.Downloads.RELATIVE_PATH, "Download/PebbleTG")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { out -> source.inputStream().use { it.copyTo(out) } }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            return uri.toString()
        }

        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "PebbleTG").apply { mkdirs() }
        val dest = File(dir, safeName)
        source.copyTo(dest, overwrite = true)
        return FileProvider.getUriForFile(context, "${context.packageName}.files", dest).toString()
    }
}
