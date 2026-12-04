package com.example.uthdocument.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uthdocument.data.AppContainer
import com.example.uthdocument.domain.model.UserProfile
import com.example.uthdocument.domain.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditProfileUiState(
    val isLoading: Boolean = true,
    val email: String = "",
    val roleName: String = "",
    val fullName: String = "",
    val studentId: String = "",
    val faculty: String = "",
    val className: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class EditProfileViewModel(
    private val repository: ProfileRepository = AppContainer.profileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        // Điền sẵn thông tin hiện tại vào form (chỉ lấy một lần để không ghi đè khi người dùng đang gõ)
        viewModelScope.launch {
            val p: UserProfile = repository.getCurrentUser().first()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    email = p.email,
                    roleName = p.role.displayName,
                    fullName = p.fullName,
                    studentId = p.studentId,
                    faculty = p.faculty,
                    className = p.className
                )
            }
        }
    }

    fun onFullNameChange(v: String) = _uiState.update { it.copy(fullName = v, error = null) }
    fun onStudentIdChange(v: String) = _uiState.update { it.copy(studentId = v, error = null) }
    fun onFacultyChange(v: String) = _uiState.update { it.copy(faculty = v, error = null) }
    fun onClassNameChange(v: String) = _uiState.update { it.copy(className = v, error = null) }

    fun save() {
        val s = _uiState.value
        if (s.isSaving) return
        val error = when {
            s.fullName.isBlank() -> "Vui lòng nhập họ tên."
            s.fullName.trim().length > 60 -> "Họ tên tối đa 60 ký tự."
            s.studentId.isNotBlank() && !s.studentId.trim().all { it.isLetterOrDigit() } ->
                "Mã số chỉ gồm chữ và số, không có khoảng trắng."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                repository.updateProfile(
                    fullName = s.fullName.trim(),
                    studentId = s.studentId.trim(),
                    faculty = s.faculty.trim(),
                    className = s.className.trim()
                )
                _uiState.update { it.copy(isSaving = false, saved = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message ?: "Không lưu được thông tin.") }
            }
        }
    }
}
