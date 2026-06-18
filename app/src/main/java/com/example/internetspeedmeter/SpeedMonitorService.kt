package com.example.internetspeedmeter

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class SpeedMonitorService : Service() {
    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private val repository = SpeedRepository()
    private lateinit var overlayManager: OverlayManager

    companion object {
        const val CHANNEL_ID = "SpeedMonitorChannel_v2" // Changed channel ID to apply badge setting
        const val NOTIFICATION_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        overlayManager = OverlayManager(this)
        createNotificationChannel()
    }

    private var monitorJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, createNotification())
        }
        
        overlayManager.showOverlay()

        if (monitorJob == null) {
            monitorJob = serviceScope.launch {
                repository.getSpeedFlow().collect { speedInfo ->
                    updateNotification(speedInfo.downloadSpeed, speedInfo.uploadSpeed)
                    overlayManager.updateSpeed(speedInfo.downloadSpeed, speedInfo.uploadSpeed)
                }
            }
        }

        return START_STICKY
    }

    private fun createNotification(download: String = "0.0 KB/s", upload: String = "0.0 KB/s"): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Internet Speed")
            .setContentText("↓ $download  ↑ $upload")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    private fun updateNotification(download: String, upload: String) {
        val notification = createNotification(download, upload)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        val name = "Speed Monitor"
        val descriptionText = "Shows real-time internet speed"
        val importance = NotificationManager.IMPORTANCE_MIN
        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
            setShowBadge(false)
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        overlayManager.hideOverlay()
    }
}
