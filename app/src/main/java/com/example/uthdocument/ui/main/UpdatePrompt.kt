package com.example.uthdocument.ui.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthdocument.data.update.AppUpdateRepository
import com.example.uthdocument.ui.theme.AppColors

/**
 * Hiện hộp thoại khi có bản mới hơn bản đang cài. Nghe Firestore theo thời gian thực,
 * nên admin vừa phát hành là máy đang mở app cũng thấy ngay.
 */
@Composable
fun UpdatePrompt() {
    val context = LocalContext.current
    val installed = remember { AppUpdateRepository.installedVersion(context) }
    val latest by remember { AppUpdateRepository.observeLatest() }.collectAsState(initial = null)
    val prefs = remember { context.getSharedPreferences("update_prompt", Context.MODE_PRIVATE) }
    var dismissedCode by remember { mutableLongStateOf(prefs.getLong("dismissed", 0L)) }

    val info = latest ?: return
    if (info.versionCode <= installed.code) return
    if (!info.force && dismissedCode >= info.versionCode) return

    AlertDialog(
        onDismissRequest = { /* bấm ra ngoài không đóng, để người dùng chọn rõ ràng */ },
        icon = { Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = AppColors.primary) },
        title = { Text("Có phiên bản mới ${info.versionName}") },
        text = {
            Column {
                Text("Bạn đang dùng bản ${installed.name}.", fontSize = 13.sp, color = Color.Gray)
                if (info.notes.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Có gì mới:", fontWeight = FontWeight.SemiBold)
                    Text(info.notes)
                }
                if (info.force) {
                    Spacer(Modifier.height(8.dp))
                    Text("Bản này bắt buộc cập nhật để tiếp tục sử dụng.", color = AppColors.primary, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { openLink(context, info.apkUrl) }) { Text("Cập nhật ngay") }
        },
        dismissButton = {
            if (!info.force) {
                TextButton(onClick = {
                    dismissedCode = info.versionCode
                    prefs.edit().putLong("dismissed", info.versionCode).apply()
                }) { Text("Để sau") }
            }
        }
    )
}

private fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, "Không mở được liên kết tải bản mới.", Toast.LENGTH_SHORT).show()
    }
}
