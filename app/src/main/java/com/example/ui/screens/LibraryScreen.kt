package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import com.example.ui.components.UploadBookBottomSheet
import com.example.data.model.Book
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterDarkSurface
import com.example.ui.theme.KhiterDarkSurfaceElevated
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary

@Composable
fun LibraryScreen(
    allBooks: List<Book>,
    onBookClick: (Book) -> Unit,
    onToggleDownload: (Book) -> Unit,
    onBookUploaded: (Book) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showUploadSheet by remember { mutableStateOf(false) }
    val tabs = listOf(
        if (isArabic) "أقرأ حالياً" else "Reading",
        if (isArabic) "المكتملة" else "Finished",
        if (isArabic) "المفضلة" else "Favorites",
        if (isArabic) "المحملة أوفلاين" else "Downloaded",
        if (isArabic) "الرفوف المخصصة" else "Custom Shelves"
    )

    val currentList = when (selectedTab) {
        0 -> allBooks.filter { it.percentRead in 1..99 || it.shelf == "reading" }
        1 -> allBooks.filter { it.percentRead == 100 || it.shelf == "finished" }
        2 -> allBooks.filter { it.shelf == "favorites" || it.shelf == "wishlist" }
        3 -> allBooks.filter { it.isDownloaded }
        else -> allBooks
    }

    val totalDownloadedMb = allBooks.filter { it.isDownloaded }.sumOf { it.fileSizeMb }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Tab Navigation
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = KhiterDarkSurface,
                contentColor = KhiterGold,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = KhiterGold
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Quick Banner for Uploading Books from Phone
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KhiterDarkSurfaceElevated)
                    .border(1.dp, KhiterGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .clickable { showUploadSheet = true }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(KhiterGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            tint = KhiterGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "رفع كتاب PDF وصورة غلاف من الهاتف" else "Upload PDF Book & Cover from Phone",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterTextPrimary
                        )
                        Text(
                            text = if (isArabic) "إضافة الغلاف، العنوان، المؤلف، وملف PDF الخاص بك" else "Import your personal files with instant reading",
                            fontSize = 10.5.sp,
                            color = KhiterTextSecondary
                        )
                    }
                }

                Button(
                    onClick = { showUploadSheet = true },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(if (isArabic) "+ رفع كتاب" else "+ Upload", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Offline storage info banner if on Downloaded tab
            if (selectedTab == 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(KhiterDarkSurfaceElevated)
                        .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.SdStorage, contentDescription = "Storage", tint = KhiterGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "مساحة الكتب المحملة: ${String.format("%.1f", totalDownloadedMb)} MB" else "Offline Storage: ${String.format("%.1f", totalDownloadedMb)} MB",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = KhiterTextPrimary
                            )
                            Text(
                                text = if (isArabic) "متاحة بالكامل بدون اتصال بالإنترنت" else "All ready for offline reading anywhere",
                                fontSize = 11.sp,
                                color = KhiterTextSecondary
                            )
                        }
                    }
                }
            }

            if (selectedTab == 4) {
                // Custom Shelves List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = { showUploadSheet = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isArabic) "رفع وإضافة كتاب جديد" else "Upload New Book", fontWeight = FontWeight.Bold)
                        }
                    }

                    val customShelves = listOf(
                        "Masterpieces of Classical Poetry" to "3 titles",
                        "Philosophy & World History" to "5 titles",
                        "Space Operas & Hard Sci-Fi" to "2 titles"
                    )

                    items(customShelves) { (shelfName, count) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(KhiterDarkCard)
                                .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Folder, contentDescription = null, tint = KhiterGold)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = shelfName, fontFamily = KhiterSerif, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = KhiterTextPrimary)
                                    Text(text = count, fontSize = 11.sp, color = KhiterTextMuted)
                                }
                            }
                        }
                    }
                }
            } else {
                // Standard Book List for the tab
                if (currentList.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isArabic) "لا توجد كتب في هذا القسم حالياً" else "No books in this shelf yet.",
                                color = KhiterTextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { showUploadSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                            ) {
                                Icon(imageVector = Icons.Default.UploadFile, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isArabic) "رفع كتاب من الهاتف الآن" else "Upload Book from Phone Now")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(currentList) { book ->
                            LibraryBookItem(
                                book = book,
                                isArabic = isArabic,
                                onClick = { onBookClick(book) },
                                onToggleDownload = { onToggleDownload(book) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Action Button to Upload Book from Phone
        ExtendedFloatingActionButton(
            onClick = { showUploadSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("library_upload_fab"),
            containerColor = KhiterGold,
            contentColor = Color.Black,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.Default.UploadFile, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isArabic) "رفع كتاب" else "Upload Book",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        if (showUploadSheet) {
            UploadBookBottomSheet(
                onDismiss = { showUploadSheet = false },
                onBookUploaded = { uploadedBook ->
                    onBookUploaded(uploadedBook)
                },
                isArabic = isArabic
            )
        }
    }
}

@Composable
private fun LibraryBookItem(
    book: Book,
    isArabic: Boolean,
    onClick: () -> Unit,
    onToggleDownload: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KhiterDarkCard)
            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 65.dp, height = 95.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(KhiterDarkBackground)
        ) {
            AsyncImage(
                model = if (book.coverUrl.startsWith("/")) java.io.File(book.coverUrl) else book.coverUrl,
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                fontFamily = KhiterSerif,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                fontSize = 12.sp,
                color = KhiterGoldDark,
                maxLines = 1
            )

            if (book.percentRead > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { book.percentRead / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = KhiterGold,
                    trackColor = KhiterDarkBorder
                )
                Text(
                    text = "${book.percentRead}% ${if (isArabic) "مكتمل" else "read"} • p.${book.currentPage}/${book.pageCount}",
                    fontSize = 10.sp,
                    color = KhiterTextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            } else {
                Text(
                    text = "${book.category} • ${book.format}",
                    fontSize = 11.sp,
                    color = KhiterTextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        IconButton(onClick = onToggleDownload) {
            Icon(
                imageVector = if (book.isDownloaded) Icons.Default.DownloadDone else Icons.Default.Bookmark,
                contentDescription = "Download",
                tint = if (book.isDownloaded) KhiterGold else KhiterTextMuted
            )
        }
    }
}
