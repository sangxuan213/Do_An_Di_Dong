package com.example.uthdocument.data.update

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.content.pm.PackageInfoCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Thông tin bản mới nhất, lưu ở Firestore: config/app_update. */
data class AppUpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val apkUrl: String,
    val notes: String,
    val force: Boolean,       // bắt buộc cập nhật (không cho bấm "Để sau")
    val publishedAt: Long
)

/** Phiên bản của app đang cài trên máy này. */
data class InstalledVersion(val code: Long, val name: String)

/**
 * Báo cập nhật cho mọi máy mà KHÔNG cần Cloud Functions / gói Blaze:
 * - Admin bấm "Thông báo cập nhật" → ghi config/app_update (versionCode của bản mới).
 * - App đang mở: nghe tài liệu này theo thời gian thực → hiện hộp thoại ngay.
 * - App đã tắt: lần chạy nền định kỳ (~15 phút) kiểm tra → hiện thông báo trên thanh thông báo.
 */
object AppUpdateRepository {
    const val DEFAULT_APK_URL =
        "https://github.com/sangxuan213/Do_An_Di_Dong/releases/latest/download/UTH-Documents.apk"

    private const val TAG = "AppUpdate"
    private val doc get() = FirebaseFirestore.getInstance().collection("config").document("app_update")

    fun installedVersion(context: Context): InstalledVersion {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, android.content.pm.PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        return InstalledVersion(PackageInfoCompat.getLongVersionCode(info), info.versionName.orEmpty())
    }

    /** Nghe bản mới nhất theo thời gian thực (null = chưa từng phát hành / không đọc được). */
    fun observeLatest(): Flow<AppUpdateInfo?> = callbackFlow {
        val registration = doc.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Không đọc được thông tin cập nhật", error)
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snapshot?.takeIf { it.exists() }?.let { parse(it.data.orEmpty()) })
        }
        awaitClose { registration.remove() }
    }

    suspend fun fetchLatest(): AppUpdateInfo? =
        doc.get().await().takeIf { it.exists() }?.let { parse(it.data.orEmpty()) }

    /** Chỉ admin ghi được (Firestore rules). */
    suspend fun publish(versionCode: Long, versionName: String, apkUrl: String, notes: String, force: Boolean) {
        doc.set(
            mapOf(
                "versionCode" to versionCode,
                "versionName" to versionName,
                "apkUrl" to apkUrl,
                "notes" to notes,
                "force" to force,
                "publishedAt" to System.currentTimeMillis(),
                "publishedBy" to FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
            )
        ).await()
    }

    private fun parse(data: Map<String, Any?>): AppUpdateInfo? {
        val code = (data["versionCode"] as? Number)?.toLong() ?: return null
        return AppUpdateInfo(
            versionCode = code,
            versionName = data["versionName"] as? String ?: code.toString(),
            apkUrl = (data["apkUrl"] as? String)?.takeIf { it.startsWith("https://") } ?: DEFAULT_APK_URL,
            notes = data["notes"] as? String ?: "",
            force = data["force"] as? Boolean ?: false,
            publishedAt = (data["publishedAt"] as? Number)?.toLong() ?: 0L
        )
    }
}
