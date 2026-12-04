package com.example.uthdocument.ui.main

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.uthdocument.data.update.AppUpdateRepository
import com.example.uthdocument.ui.theme.AppColors

/**
 * Bắt buộc cập nhật (kiểu Liên Quân): còn bản mới hơn bản đang cài thì app bị chặn bởi
 * hộp thoại không đóng được, chỉ có nút "Cập nhật ngay". Nghe Firestore theo thời gian
 * thực nên admin vừa phát hành là máy đang mở app cũng bị chặn ngay. Đặt ở MainActivity
 * nên chặn cả màn đăng nhập.
 */
@Composable
fun UpdatePrompt() {
    val context = LocalContext.current
    val installed = remember { AppUpdateRepository.installedVersion(context) }
    val latest by remember { AppUpdateRepository.observeLatest() }.collectAsState(initial = null)

    val info = latest ?: return
    if (info.versionCode <= installed.code) return

    // Nút Back không đóng được hộp thoại
    BackHandler(enabled = true) { }

    Dialog(
        onDismissRequest = { /* không cho đóng */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                modifier = Modifier.fillMaxWidth().padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Default.SystemUpdate, contentDescription = null,
                        tint = AppColors.primary, modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Đã có phiên bản mới ${info.versionName}",
                        fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        color = AppColors.onSurface, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Bạn đang dùng bản ${installed.name}. Vui lòng cập nhật để tiếp tục sử dụng.",
                        fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center
                    )
                    if (info.notes.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(AppColors.tint, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("Có gì mới", fontWeight = FontWeight.SemiBold, color = AppColors.onSurface)
                            Spacer(Modifier.height(4.dp))
                            Text(info.notes, fontSize = 14.sp, color = AppColors.onSurface)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { openLink(context, info.apkUrl) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.primary),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Cập nhật ngay", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

private fun openLink(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, "Không mở được liên kết tải bản mới.", Toast.LENGTH_SHORT).show()
    }
}
