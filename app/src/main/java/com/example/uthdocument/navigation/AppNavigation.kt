package com.example.uthdocument.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uthdocument.data.AppContainer
import com.example.uthdocument.ui.add.AddDocumentScreen
import com.example.uthdocument.ui.admin.AdminScreen
import com.example.uthdocument.ui.chat.ChatScreen
import com.example.uthdocument.ui.chat.ConversationsScreen
import com.example.uthdocument.ui.courses.CourseDetailScreen
import com.example.uthdocument.ui.detail.DocumentDetailScreen
import com.example.uthdocument.ui.downloads.DownloadsScreen
import com.example.uthdocument.ui.notifications.NotificationsScreen
import com.example.uthdocument.ui.login.LoginScreen
import com.example.uthdocument.ui.login.RegisterScreen
import com.example.uthdocument.ui.main.MainScreen
import com.example.uthdocument.ui.profile.EditProfileScreen
import com.example.uthdocument.ui.social.MyDocumentsScreen
import com.example.uthdocument.ui.social.UserProfileScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val ADMIN = "admin"
    const val DOCUMENT = "document/{id}"
    const val ADD_DOCUMENT = "add_document"
    const val COURSE = "course/{id}"
    const val USER = "user/{uid}"
    const val MY_DOCUMENTS = "my_documents"
    const val CHATS = "chats"
    const val CHAT = "chat/{chatId}"
    const val NOTIFICATIONS = "notifications"
    const val DOWNLOADS = "downloads"
    const val EDIT_PROFILE = "edit_profile"

    fun document(id: String) = "document/$id"
    fun course(id: String) = "course/$id"
    fun user(uid: String) = "user/$uid"
    fun chat(chatId: String) = "chat/$chatId"
}

@Composable
fun AppNavigation(
    pendingRoute: String? = null,
    onPendingRouteHandled: () -> Unit = {},
    navController: NavHostController = rememberNavController()
) {
    // Đã đăng nhập từ lần trước thì vào thẳng màn hình chính
    val startDestination = remember {
        if (AppContainer.sessionRepository.isLoggedIn()) Routes.MAIN else Routes.LOGIN
    }

    // Bấm vào thông báo (bài mới của người theo dõi, tin nhắn) thì mở thẳng màn đó (chỉ khi đã đăng nhập)
    LaunchedEffect(pendingRoute) {
        if (pendingRoute != null) {
            if (AppContainer.sessionRepository.isLoggedIn()) {
                navController.navigate(pendingRoute)
            }
            onPendingRouteHandled()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        
        // Màn hình Đăng nhập
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN) {
                        // Xóa lịch sử điều hướng, không cho user bấm Back quay lại trang Login
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Routes.REGISTER) }
            )
        }

        // Màn hình Đăng ký (tạo xong tự đăng nhập và vào màn hình chính)
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // Màn hình Chính (chứa Bottom Navigation)
        composable(Routes.MAIN) {
            MainScreen(
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) },
                onAddDocumentClick = { navController.navigate(Routes.ADD_DOCUMENT) },
                onCourseClick = { id -> navController.navigate(Routes.course(id)) },
                onNavigateToAdmin = { navController.navigate(Routes.ADMIN) },
                onNavigateToMyDocuments = { navController.navigate(Routes.MY_DOCUMENTS) },
                onNavigateToMessages = { navController.navigate(Routes.CHATS) },
                onNavigateToNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onNavigateToDownloads = { navController.navigate(Routes.DOWNLOADS) },
                onNavigateToEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }

        // Chỉnh sửa thông tin cá nhân (mở từ Trang chủ hoặc màn Cá nhân)
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen(onBack = { navController.popBackStack() })
        }

        // Màn hình Quản trị Admin
        composable(Routes.ADMIN) {
            AdminScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAddDocument = { navController.navigate(Routes.ADD_DOCUMENT) },
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) }
            )
        }

        // Màn hình thêm tài liệu (nút FAB)
        composable(Routes.ADD_DOCUMENT) {
            AddDocumentScreen(onBack = { navController.popBackStack() })
        }

        // Màn hình chi tiết môn học (danh sách tài liệu của môn)
        composable(
            route = Routes.COURSE,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            CourseDetailScreen(
                courseId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) }
            )
        }

        // Tài liệu mình đã đăng
        composable(Routes.MY_DOCUMENTS) {
            MyDocumentsScreen(
                onBack = { navController.popBackStack() },
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) },
                onAddDocument = { navController.navigate(Routes.ADD_DOCUMENT) }
            )
        }

        // Thông báo (chuông ở trang chủ)
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                onBack = { navController.popBackStack() },
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) },
                onChatClick = { chatId -> navController.navigate(Routes.chat(chatId)) }
            )
        }

        // Tài liệu đã tải về máy
        composable(Routes.DOWNLOADS) {
            DownloadsScreen(
                onBack = { navController.popBackStack() },
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) }
            )
        }

        // Danh sách tin nhắn
        composable(Routes.CHATS) {
            ConversationsScreen(
                onBack = { navController.popBackStack() },
                onOpenChat = { chatId -> navController.navigate(Routes.chat(chatId)) }
            )
        }

        // Một cuộc trò chuyện
        composable(
            route = Routes.CHAT,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { entry ->
            ChatScreen(
                chatId = entry.arguments?.getString("chatId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }

        // Trang cá nhân công khai của một người (người đăng tài liệu)
        composable(
            route = Routes.USER,
            arguments = listOf(navArgument("uid") { type = NavType.StringType })
        ) { entry ->
            UserProfileScreen(
                uid = entry.arguments?.getString("uid").orEmpty(),
                onBack = { navController.popBackStack() },
                onDocumentClick = { id -> navController.navigate(Routes.document(id)) },
                onOpenChat = { chatId -> navController.navigate(Routes.chat(chatId)) }
            )
        }

        // Màn hình chi tiết / xem tài liệu
        composable(
            route = Routes.DOCUMENT,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            DocumentDetailScreen(
                documentId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onUploaderClick = { uid -> navController.navigate(Routes.user(uid)) }
            )
        }
    }
}
