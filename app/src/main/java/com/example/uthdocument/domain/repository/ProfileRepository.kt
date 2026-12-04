package com.example.uthdocument.domain.repository

import com.example.uthdocument.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // Thông tin người dùng đang đăng nhập (tự cập nhật khi hồ sơ thay đổi)
    fun getCurrentUser(): Flow<UserProfile>

    // Cập nhật thông tin cá nhân của người đang đăng nhập (không đổi email, vai trò)
    suspend fun updateProfile(fullName: String, studentId: String, faculty: String, className: String)
}
