package com.example.uthdocument.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uthdocument.ui.theme.AccentColor
import com.example.uthdocument.ui.theme.AppColors
import com.example.uthdocument.ui.theme.ThemeMode
import com.example.uthdocument.ui.theme.ThemeState

/** Thẻ "Giao diện" ở màn Cá nhân: chọn sáng / tối / theo hệ thống và màu chủ đạo. Đổi là áp dụng ngay. */
@Composable
fun AppearanceSettings() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Giao diện", fontWeight = FontWeight.Bold, color = AppColors.title)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = ThemeState.mode == mode,
                        onClick = { ThemeState.updateMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }

            Text("Màu chủ đạo", fontSize = 13.sp, color = Color.Gray)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AccentColor.entries.forEach { accent ->
                    val selected = ThemeState.accent == accent
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accent.primary)
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = if (selected) AppColors.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { ThemeState.updateAccent(accent) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = accent.label, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Text(
                text = ThemeState.accent.label,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
