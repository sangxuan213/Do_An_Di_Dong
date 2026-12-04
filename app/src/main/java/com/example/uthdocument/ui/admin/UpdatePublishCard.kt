package com.example.uthdocument.ui.admin

import android.app.Application
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthdocument.data.update.AppUpdateInfo
import com.example.uthdocument.data.update.AppUpdateRepository
import com.example.uthdocument.ui.theme.AppColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UpdatePublishState(
    val apkUrl: String = AppUpdateRepository.DEFAULT_APK_URL,
    val notes: String = "",
    val force: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null
)

class UpdatePublishViewModel(application: Application) : AndroidViewModel(application) {

    /** Phiên bản của app đang cài trên máy admin = phiên bản sẽ được thông báo. */
    val installed = AppUpdateRepository.installedVersion(application)

    val latest: StateFlow<AppUpdateInfo?> = AppUpdateRepository.observeLatest()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _state = MutableStateFlow(UpdatePublishState())
    val state: StateFlow<UpdatePublishState> = _state.asStateFlow()

    fun onUrlChange(v: String) = _state.update { it.copy(apkUrl = v) }
    fun onNotesChange(v: String) = _state.update { it.copy(notes = v) }
    fun onForceChange(v: Boolean) = _state.update { it.copy(force = v) }

    fun publish() {
        val s = _state.value
        if (s.isSaving) return
        if (!s.apkUrl.trim().startsWith("https://")) {
            _state.update { it.copy(message = "Link tải phải bắt đầu bằng https://") }
            return
        }
        val current = latest.value
        if (current != null && current.versionCode >= installed.code) {
            _state.update {
                it.copy(message = "Bản ${installed.name} (mã ${installed.code}) không mới hơn bản đã thông báo (mã ${current.versionCode}). Hãy tăng versionCode trong app/build.gradle.kts rồi cài bản mới lên máy này trước.")
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, message = null) }
            try {
                AppUpdateRepository.publish(installed.code, installed.name, s.apkUrl.trim(), s.notes.trim(), s.force)
                _state.update { it.copy(isSaving = false, message = "Đã thông báo bản ${installed.name} tới mọi máy.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false, message = "Không phát hành được: ${e.message}") }
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null) }
}

/** Thẻ ở tab Tổng quan của Admin: thông báo bản cập nhật mới cho mọi máy. */
@Composable
fun UpdatePublishCard(viewModel: UpdatePublishViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val latest by viewModel.latest.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearMessage()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = AppColors.primary)
                Spacer(Modifier.width(8.dp))
                Text("Phát hành bản cập nhật", fontWeight = FontWeight.Bold, color = AppColors.title)
            }
            Text(
                "Máy này đang cài bản ${viewModel.installed.name} (mã ${viewModel.installed.code}). " +
                    (latest?.let { "Bản đã thông báo gần nhất: ${it.versionName} (mã ${it.versionCode})." }
                        ?: "Chưa thông báo bản nào."),
                fontSize = 12.sp,
                color = Color.Gray
            )
            OutlinedTextField(
                value = state.apkUrl,
                onValueChange = viewModel::onUrlChange,
                label = { Text("Link tải APK") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::onNotesChange,
                label = { Text("Có gì mới (tùy chọn)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = state.force, onCheckedChange = viewModel::onForceChange)
                Text("Bắt buộc cập nhật (ẩn nút \"Để sau\")", fontSize = 13.sp)
            }
            Button(
                onClick = viewModel::publish,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.primary),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Thông báo cập nhật tới mọi máy", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
