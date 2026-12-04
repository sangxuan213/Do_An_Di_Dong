package com.example.uthdocument.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color

/** Giao diện của app: sáng / tối / theo hệ thống và màu chủ đạo, chọn ở màn Cá nhân → Giao diện. */
@Composable
fun UTHDocumentTheme(content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    SideEffect { ThemeState.systemDark = systemDark }

    val colorScheme = if (ThemeState.isDark) {
        darkColorScheme(
            primary = AppColors.primary,
            onPrimary = Color.White,
            secondary = AppColors.deep,
            onSecondary = Color.White,
            background = AppColors.background,
            onBackground = AppColors.onSurface,
            surface = AppColors.surface,
            onSurface = AppColors.onSurface,
            surfaceVariant = AppColors.tint,
            onSurfaceVariant = Color(0xFFB4BCC8),
            primaryContainer = AppColors.tint,
            onPrimaryContainer = AppColors.title
        )
    } else {
        lightColorScheme(
            primary = AppColors.primary,
            onPrimary = Color.White,
            secondary = AppColors.deep,
            onSecondary = Color.White,
            background = AppColors.background,
            onBackground = AppColors.onSurface,
            surface = AppColors.surface,
            onSurface = AppColors.onSurface,
            surfaceVariant = AppColors.tint,
            onSurfaceVariant = Color(0xFF5A6472),
            primaryContainer = AppColors.tint,
            onPrimaryContainer = AppColors.title
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
