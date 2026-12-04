package com.example.uthdocument.ui.home

import com.example.uthdocument.ui.theme.AppColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.uthdocument.ui.util.normalizedForSearch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uthdocument.domain.model.Category
import com.example.uthdocument.domain.model.Document
import com.example.uthdocument.domain.model.DocumentType
import com.example.uthdocument.ui.bookmark.BookmarkViewModel
import com.example.uthdocument.ui.chat.UnreadMessagesViewModel
import com.example.uthdocument.ui.components.DocumentItem
import com.example.uthdocument.ui.notifications.NotificationsViewModel
import com.example.uthdocument.ui.profile.ProfileViewModel

private val UthNavy: Color get() = AppColors.title
private val UthTeal: Color get() = AppColors.primary
private val UthBlue: Color get() = AppColors.primary
private val UthBackground: Color get() = AppColors.background

@Composable
fun HomeScreen(
    onDocumentClick: (String) -> Unit = {},
    onNavigateToChat: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
    bookmarkViewModel: BookmarkViewModel = viewModel(),
    notificationsViewModel: NotificationsViewModel = viewModel(),
    unreadViewModel: UnreadMessagesViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val profile = profileViewModel.profile.collectAsState().value
    val recent = viewModel.recentDocuments.collectAsState().value
    val latest = viewModel.latestDocuments.collectAsState().value
    val bookmarkedIds = bookmarkViewModel.bookmarkedIds.collectAsState().value
    val unseenNotifications = notificationsViewModel.unseenCount.collectAsState().value
    val unreadMessages = unreadViewModel.unreadCount.collectAsState().value

    var selectedCategoryFilter by remember { mutableStateOf<Category?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val searchKey = remember(searchQuery) { searchQuery.trim().normalizedForSearch() }

    if (recent == null || latest == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(UthBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = UthTeal)
        }
        return
    }

    val filteredLatest = remember(latest, selectedCategoryFilter, searchKey) {
        latest.filter { doc ->
            val matchesCategory = selectedCategoryFilter == null || doc.category == selectedCategoryFilter
            val matchesSearch = searchKey.isEmpty() ||
                    doc.title.normalizedForSearch().contains(searchKey) ||
                    doc.category.displayName.normalizedForSearch().contains(searchKey)
            matchesCategory && matchesSearch
        }
    }

    val filteredRecent = remember(recent, searchKey) {
        if (searchKey.isEmpty()) recent
        else recent.filter { doc ->
            doc.title.normalizedForSearch().contains(searchKey) ||
                    doc.category.displayName.normalizedForSearch().contains(searchKey)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(UthBackground),
        contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Banner UTH
        item {
            HomeHeaderBanner(
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onNavigateToChat = onNavigateToChat,
                onNavigateToNotifications = onNavigateToNotifications,
                unreadMessages = unreadMessages,
                unseenNotifications = unseenNotifications,
                userName = profile?.fullName,
                userDetail = profile?.let { p -> listOf(p.faculty, p.className).filter { it.isNotBlank() }.joinToString(" • ") },
                onEditProfile = onNavigateToEditProfile
            )
        }

        // 2. Danh mục Nhanh (Filter Chips)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Danh mục tài liệu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UthNavy
                    )
                    if (selectedCategoryFilter != null) {
                        Text(
                            text = "Xóa lọc",
                            fontSize = 12.sp,
                            color = UthBlue,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { selectedCategoryFilter = null }
                                .padding(4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        CategoryChip(
                            label = "Tất cả",
                            isSelected = selectedCategoryFilter == null,
                            onClick = { selectedCategoryFilter = null }
                        )
                    }
                    items(Category.entries.toTypedArray()) { category ->
                        CategoryChip(
                            label = category.displayName,
                            isSelected = selectedCategoryFilter == category,
                            onClick = { selectedCategoryFilter = category }
                        )
                    }
                }
            }
        }

        // 3. Mục "Tiếp tục học" (Carousel Card Ngang)
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        tint = UthTeal,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tiếp tục học",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UthNavy
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        color = UthTeal.copy(alpha = 0.1f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "${filteredRecent.size}",
                            color = UthTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredRecent.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface)
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "Không có tài liệu đọc dở phù hợp." else "Bạn chưa có tài liệu nào đang đọc dở. Hãy bắt đầu học ngay nhé!",
                            color = Color.Gray,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredRecent, key = { "recent_${it.id}" }) { doc ->
                            InProgessDocumentCard(
                                document = doc,
                                isBookmarked = doc.id in bookmarkedIds,
                                onBookmarkClick = { bookmarkViewModel.toggle(doc.id) },
                                onClick = { onDocumentClick(doc.id) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Mục "Tài liệu mới nhất" / "Kết quả tìm kiếm" (Danh sách Dọc)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "Kết quả tìm kiếm \"${searchQuery.trim()}\""
                            selectedCategoryFilter != null -> "Kho tài liệu ${selectedCategoryFilter?.displayName}"
                            else -> "Tài liệu mới nhất"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = UthNavy
                    )
                }
            }
        }

        if (filteredLatest.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface)
                ) {
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "Không tìm thấy tài liệu nào phù hợp với \"${searchQuery.trim()}\"."
                            selectedCategoryFilter != null -> "Không tìm thấy tài liệu trong danh mục này."
                            else -> "Chưa có tài liệu nào."
                        },
                        color = Color.Gray,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredLatest, key = { "latest_${it.id}" }) { doc ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    DocumentItem(
                        document = doc,
                        isBookmarked = doc.id in bookmarkedIds,
                        onBookmarkClick = { bookmarkViewModel.toggle(doc.id) },
                        onClick = { onDocumentClick(doc.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderBanner(
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onNavigateToChat: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    unreadMessages: Int = 0,
    unseenNotifications: Int = 0,
    userName: String? = null,
    userDetail: String? = null,
    onEditProfile: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(AppColors.deep, UthTeal)
                )
            )
            .padding(top = 24.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Ảnh đại diện + lời chào: bấm vào để chỉnh sửa thông tin cá nhân
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEditProfile)
                        .padding(vertical = 2.dp)
                ) {
                    val initial = userName?.trim()?.split(" ")?.lastOrNull()?.firstOrNull()?.uppercase() ?: "U"
                    Box {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initial, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Chỉnh sửa thông tin",
                                tint = UthTeal,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Xin chào, ${userName?.trim()?.split(" ")?.lastOrNull() ?: "Sinh viên UTH"} 👋",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userDetail?.takeIf { it.isNotBlank() } ?: "Chạm để cập nhật thông tin của bạn",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BadgedBox(
                        badge = {
                            if (unreadMessages > 0) Badge { Text(if (unreadMessages > 9) "9+" else "$unreadMessages") }
                        }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(onClick = onNavigateToChat) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Tin nhắn",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    BadgedBox(
                        badge = {
                            if (unseenNotifications > 0) Badge { Text(if (unseenNotifications > 9) "9+" else "$unseenNotifications") }
                        }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(onClick = onNavigateToNotifications) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Thông báo",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Search Input Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Tìm kiếm bài giảng, đề thi, giáo trình UTH...",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Tìm kiếm",
                        tint = Color.Gray
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Xóa tìm kiếm",
                                tint = Color.Gray
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedBorderColor = UthTeal,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) UthTeal else Color.White,
        shadowElevation = if (isSelected) 2.dp else 1.dp
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else UthNavy,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun InProgessDocumentCard(
    document: Document,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(220.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Type Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (document.type) {
                        DocumentType.PDF -> Color(0xFFFFEBEE)
                        DocumentType.DOCX -> Color(0xFFE3F2FD)
                        DocumentType.PPTX -> Color(0xFFFFF3E0)
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = when (document.type) {
                                DocumentType.PDF -> Icons.Default.PictureAsPdf
                                DocumentType.DOCX -> Icons.Default.Description
                                DocumentType.PPTX -> Icons.Default.Slideshow
                            },
                            contentDescription = null,
                            tint = when (document.type) {
                                DocumentType.PDF -> Color(0xFFD32F2F)
                                DocumentType.DOCX -> Color(0xFF1976D2)
                                DocumentType.PPTX -> Color(0xFFE65100)
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = document.type.extension,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (document.type) {
                                DocumentType.PDF -> Color(0xFFD32F2F)
                                DocumentType.DOCX -> Color(0xFF1976D2)
                                DocumentType.PPTX -> Color(0xFFE65100)
                            }
                        )
                    }
                }

                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) UthTeal else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = document.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = UthNavy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp,
                modifier = Modifier.height(36.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = document.category.displayName,
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Đã học ${(document.progress * 100).toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = UthTeal
                )
                Text(
                    text = "${"%.1f".format(document.sizeInMb)} MB",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { document.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = UthTeal,
                trackColor = UthTeal.copy(alpha = 0.15f)
            )
        }
    }
}
