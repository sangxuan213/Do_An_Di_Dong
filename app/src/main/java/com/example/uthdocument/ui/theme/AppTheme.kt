package com.example.uthdocument.ui.theme

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Chế độ sáng / tối. */
enum class ThemeMode(val label: String) {
    SYSTEM("Theo hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối")
}

/** Màu chủ đạo người dùng chọn: màu chính + màu đậm (đầu trang, tiêu đề). */
enum class AccentColor(val label: String, val primary: Color, val deep: Color) {
    TEAL("Xanh UTH", Color(0xFF007B7A), Color(0xFF002D58)),
    BLUE("Xanh dương", Color(0xFF3B71F7), Color(0xFF1A3A8F)),
    PURPLE("Tím", Color(0xFF7C4DFF), Color(0xFF311B92)),
    PINK("Hồng", Color(0xFFE91E63), Color(0xFF880E4F)),
    ORANGE("Cam", Color(0xFFF57C00), Color(0xFF7A3500)),
    GREEN("Xanh lá", Color(0xFF2E7D32), Color(0xFF1B4D20))
}

/**
 * Lựa chọn giao diện của người dùng, lưu trên máy (SharedPreferences).
 * Là trạng thái Compose nên đổi ở đâu thì mọi màn hình tự vẽ lại theo.
 */
object ThemeState {
    private const val PREFS_NAME = "app_theme"
    private const val KEY_MODE = "mode"
    private const val KEY_ACCENT = "accent"

    private var prefs: SharedPreferences? = null

    var mode by mutableStateOf(ThemeMode.SYSTEM)
        private set
    var accent by mutableStateOf(AccentColor.TEAL)
        private set

    /** Hệ thống đang ở chế độ tối hay không (cập nhật từ UTHDocumentTheme). */
    var systemDark by mutableStateOf(false)

    val isDark: Boolean
        get() = when (mode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    /** Gọi một lần trong MainActivity.onCreate, trước setContent. */
    fun init(context: Context) {
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        mode = ThemeMode.entries.firstOrNull { it.name == p.getString(KEY_MODE, null) } ?: ThemeMode.SYSTEM
        accent = AccentColor.entries.firstOrNull { it.name == p.getString(KEY_ACCENT, null) } ?: AccentColor.TEAL
        systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    }

    fun updateMode(value: ThemeMode) {
        mode = value
        prefs?.edit()?.putString(KEY_MODE, value.name)?.apply()
    }

    fun updateAccent(value: AccentColor) {
        accent = value
        prefs?.edit()?.putString(KEY_ACCENT, value.name)?.apply()
    }
}

/**
 * Bảng màu dùng chung cho các màn hình, tự đổi theo chế độ sáng/tối và màu chủ đạo.
 * Đọc được ở bất kỳ đâu (không cần @Composable); màn hình đang hiển thị sẽ tự vẽ lại khi đổi.
 */
object AppColors {
    private val dark: Boolean get() = ThemeState.isDark
    private val accent: AccentColor get() = ThemeState.accent

    /** Màu chính: nút, biểu tượng, chip đang chọn. */
    val primary: Color get() = if (dark) lerp(accent.primary, Color.White, 0.15f) else accent.primary

    /** Màu đậm cho nền đầu trang / thanh tiêu đề (chữ trắng đặt lên trên). */
    val deep: Color get() = if (dark) lerp(accent.deep, Color.Black, 0.3f) else accent.deep

    /** Màu chữ nhấn mạnh (tiêu đề, tên) đặt trên nền thẻ. */
    val title: Color get() = if (dark) lerp(accent.primary, Color.White, 0.72f) else accent.deep

    val background: Color get() = if (dark) Color(0xFF0F1419) else Color(0xFFF8FAFC)
    val surface: Color get() = if (dark) Color(0xFF1B2128) else Color.White
    val onSurface: Color get() = if (dark) Color(0xFFE6E9EE) else Color(0xFF1B1F24)

    /** Nền nhạt pha màu chủ đạo (ô ghi chú, bong bóng chat, dòng thông báo mới). */
    val tint: Color get() = if (dark) lerp(accent.primary, Color(0xFF1B2128), 0.72f) else lerp(accent.primary, Color.White, 0.88f)

    /** Nền thẻ cảnh báo (tài khoản bị khóa). */
    val dangerTint: Color get() = if (dark) Color(0xFF3A1F22) else Color(0xFFFDF0F0)
}
