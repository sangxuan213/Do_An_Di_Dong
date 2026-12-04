package com.example.uthdocument.data.repository

import com.example.uthdocument.domain.model.UserProfile
import com.example.uthdocument.domain.model.UserRole
import com.example.uthdocument.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Bản giả (USE_FAKE_AUTH = true): giữ hồ sơ trong bộ nhớ, sửa được để thử giao diện. */
class FakeProfileRepositoryImpl : ProfileRepository {

    override fun getCurrentUser(): Flow<UserProfile> = store.asStateFlow()

    override suspend fun updateProfile(fullName: String, studentId: String, faculty: String, className: String) {
        store.update { it.copy(fullName = fullName, studentId = studentId, faculty = faculty, className = className) }
    }

    private companion object {
        val store = MutableStateFlow(
            UserProfile(
                fullName = "Nguyễn Văn A",
                studentId = "2251012345",
                faculty = "Công nghệ thông tin",
                className = "CN22A",
                email = "2251012345@ut.edu.vn",
                role = UserRole.STUDENT
            )
        )
    }
}
