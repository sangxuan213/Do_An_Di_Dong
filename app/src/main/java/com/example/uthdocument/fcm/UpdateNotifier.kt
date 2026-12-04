package com.example.uthdocument.fcm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.uthdocument.R
import com.example.uthdocument.data.update.AppUpdateRepository

/** Khi app đang tắt: hiện thông báo "Có bản cập nhật mới" (mỗi phiên bản chỉ báo một lần). */
object UpdateNotifier {
    private const val CHANNEL_ID = "uth_update_channel"
    private const val PREFS = "update_notifier"
    private const val KEY_NOTIFIED = "notified_version"
    private const val NOTIFICATION_ID = 2001

    suspend fun checkNow(context: Context) {
        val latest = AppUpdateRepository.fetchLatest() ?: return
        val installed = AppUpdateRepository.installedVersion(context)
        if (latest.versionCode <= installed.code) return

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_NOTIFIED, 0L) >= latest.versionCode) return

        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Cập nhật ứng dụng", NotificationManager.IMPORTANCE_HIGH)
            )
        }

        // Bấm vào thông báo là mở thẳng link tải bản mới
        val pending = PendingIntent.getActivity(
            context, NOTIFICATION_ID,
            Intent(Intent.ACTION_VIEW, Uri.parse(latest.apkUrl)),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = latest.notes.ifBlank { "Bấm để tải và cài đặt phiên bản mới." }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Có bản cập nhật UTH Documents ${latest.versionName}")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        prefs.edit().putLong(KEY_NOTIFIED, latest.versionCode).apply()
    }
}
