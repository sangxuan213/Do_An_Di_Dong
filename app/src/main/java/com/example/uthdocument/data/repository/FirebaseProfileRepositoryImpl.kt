package com.example.uthdocument.data.repository

import android.util.Log
import com.example.uthdocument.domain.model.UserProfile
import com.example.uthdocument.domain.model.UserRole
import com.example.uthdocument.domain.repository.ProfileRepository
import com.example.uthdocument.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Hồ sơ người dùng ở Firestore (users/{uid}), theo mô hình User của Bạn B.
 * Nghe thay đổi theo thời gian thực: sửa thông tin xong thì Trang chủ, Cá nhân... tự cập nhật.
 */
class FirebaseProfileRepositoryImpl(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ProfileRepository {

    override fun getCurrentUser(): Flow<UserProfile> = callbackFlow {
        val firebaseUser = auth.currentUser
        val email = firebaseUser?.email.orEmpty()
        if (firebaseUser == null) {
            trySend(fallback(null, email))
            awaitClose { }
            return@callbackFlow
        }
        val registration = firestore.collection(USERS).document(firebaseUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Không đọc được hồ sơ", error)
                    trySend(fallback(null, email))
                    return@addSnapshotListener
                }
                val user = snapshot?.takeIf { it.exists() }?.toObject(User::class.java)
                trySend(fallback(user, email))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun updateProfile(fullName: String, studentId: String, faculty: String, className: String) {
        val user = auth.currentUser ?: throw IllegalStateException("Bạn chưa đăng nhập.")
        val ref = firestore.collection(USERS).document(user.uid)
        val changes = mapOf(
            "fullName" to fullName,
            "studentId" to studentId,
            "faculty" to faculty,
            "className" to className
        )
        try {
            if (ref.get().await().exists()) {
                ref.update(changes).await()
            } else {
                // Chưa có hồ sơ: tạo mới, vai trò mặc định là sinh viên (khớp Firestore rules)
                ref.set(changes + mapOf("uid" to user.uid, "email" to user.email.orEmpty(), "role" to "STUDENT")).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Cập nhật hồ sơ thất bại", e)
            val denied = e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            throw IllegalStateException(
                if (denied) "Không có quyền cập nhật hồ sơ. Hãy kiểm tra Firestore rules cho collection users."
                else "Không lưu được thông tin: ${e.message}",
                e
            )
        }
    }

    /** Thiếu thông tin nào thì lấy tạm từ email đăng nhập. */
    private fun fallback(user: User?, email: String): UserProfile {
        val idFromEmail = email.substringBefore('@')
        return UserProfile(
            fullName = user?.fullName?.ifBlank { null } ?: idFromEmail.ifBlank { "Người dùng" },
            studentId = user?.studentId?.ifBlank { null } ?: idFromEmail,
            faculty = user?.faculty.orEmpty(),
            className = user?.className.orEmpty(),
            email = user?.email?.ifBlank { null } ?: email,
            role = parseRole(user?.role)
        )
    }

    /** Vai trò chỉ lấy từ trường role trong Firestore; không suy ra từ email. */
    private fun parseRole(raw: String?): UserRole =
        UserRole.entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: UserRole.STUDENT

    private companion object {
        const val USERS = "users"
        const val TAG = "FirebaseProfile"
    }
}
