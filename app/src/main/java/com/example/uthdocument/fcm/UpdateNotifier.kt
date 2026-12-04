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

/**
 * Khi app đang tắt: chừng nào chưa cập nhật thì thông báo "Có bản cập nhật" còn hiện mãi.
 * Thông báo được ghim (không vuốt đi được trên đa số máy), và mỗi lượt kiểm tra nền
 * (~15 phút) lại hiện lại + rung/chuông nếu người dùng đã xóa nó. Cài bản mới là tự biến mất.
 */
object UpdateNotifier {
    private const val CHANNEL_ID = "uth_update_channel"
    private const val NOTIFICATION_ID = 2001

    suspend fun checkNow(context: Context) {
        val latest = AppUpdateRepository.fetchLatest() ?: return
        val installed = AppUpdateRepository.installedVersion(context)

        if (latest.versionCode <= installed.code) {
            // Đã cập nhật: gỡ thông báo cũ nếu còn
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
            return
        }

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
        val text = "Bạn cần cập nhật lên bản ${latest.versionName} để tiếp tục sử dụng. Bấm để tải về." +
            if (latest.notes.isNotBlank()) "\nCó gì mới: ${latest.notes}" else ""
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Cần cập nhật UTH Documents ${latest.versionName}")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setOngoing(true)        // ghim, không vuốt đi được
            .setAutoCancel(false)    // bấm vào cũng không mất, tới khi cài bản mới
            .setOnlyAlertOnce(false) // mỗi lần hiện lại đều rung/chuông
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
