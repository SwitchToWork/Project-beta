package com.pebblify.tg.dl

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.pebblify.tg.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Keeps the process alive and the notification up while files are downloading. */
class DownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        createChannel()
        scope.launch {
            DownloadManager.items.collect { items ->
                if (items.isEmpty()) return@collect
                val active = items.any { it.isActive() }
                getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, buildNotification(items, active))
                if (!active) stopSelf()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val items = DownloadManager.items.value
        val active = items.any { it.isActive() }
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(items, active),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, getString(R.string.download_channel), NotificationManager.IMPORTANCE_LOW),
        )
    }

    private fun buildNotification(
        items: List<DownloadItem>,
        active: Boolean,
    ): Notification {
        val current =
            items.firstOrNull { it.state == DownloadState.Downloading }
                ?: items.firstOrNull { it.state == DownloadState.Queued }
                ?: items.lastOrNull { it.state == DownloadState.Done }
        val progress = current?.let { if (it.size > 0) ((it.downloaded * 100) / it.size).toInt().coerceIn(0, 100) else 0 } ?: 0
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(getString(if (active) R.string.download_notification else R.string.download_notification_done))
            .setContentText(current?.name.orEmpty())
            .setOnlyAlertOnce(true)
            .setOngoing(active)
            .setProgress(100, progress, false)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "downloads"
        private const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, DownloadService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}

private fun DownloadItem.isActive(): Boolean =
    state == DownloadState.Queued || state == DownloadState.Downloading || state == DownloadState.Saving
