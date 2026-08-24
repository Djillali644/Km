package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Book
import com.example.data.repository.InitialCatalog
import com.example.ui.components.BookCoverCard
import com.example.ui.components.resolveBookCoverModel
import com.example.ui.components.KhiterSearchBar
import com.example.ui.theme.KhiterAmber
import com.example.ui.theme.KhiterBlue
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterDarkSurface
import com.example.ui.theme.KhiterDarkSurfaceElevated
import com.example.ui.theme.KhiterEmerald
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterPurple
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary
import com.example.ui.theme.KhiterWine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    books: List<Book>,
    continueReadingList: List<Book>,
    onlineSearchResults: List<Book>,
    isSearchingOnline: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isArabic: Boolean,
    onBookClick: (Book) -> Unit,
    onCategoryClick: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenUploadSheet: () -> Unit = {},
    onOpenSyncSheet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showBarcodeDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showAllCategoriesSheet by remember { mutableStateOf(false) }
    var showAllCommunityUploadsSheet by remember { mutableStateOf(false) }

    val featuredBooks = books.filter { it.isFeatured }
    val bestsellers = books.filter { it.isBestseller }
    val freeBooks = books.filter { it.price == 0.0 }
    val audioBooks = books.filter { it.audioDurationMinutes > 0 }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Search Bar
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                KhiterSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = if (isArabic) "ابحث عن كتاب، كاتب، أو رقم ISBN..." else "Search books, authors, or ISBN",
                    onVoiceClick = { showVoiceDialog = true },
                    onScanClick = { showBarcodeDialog = true }
                )
            }
        }

        // Online & Local Search Results if user is querying
        if (searchQuery.isNotBlank()) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isArabic) "نتائج البحث عن \"$searchQuery\"" else "Search Results for \"$searchQuery\"",
                            fontFamily = KhiterSerif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterTextPrimary
                        )

                        if (isSearchingOnline) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = KhiterGold,
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val localMatches = books.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.author.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true) ||
                        it.titleArabic.contains(searchQuery, ignoreCase = true) ||
                        it.authorArabic.contains(searchQuery, ignoreCase = true)
                    }

                    val combinedResults = (localMatches + onlineSearchResults).distinctBy { it.title }

                    if (combinedResults.isEmpty() && !isSearchingOnline) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "لم نجد نتائج مطابقة، جرب كلمة بحث أخرى" else "No books found. Try searching for authors, titles, or subjects.",
                                color = KhiterTextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            combinedResults.forEach { book ->
                                SearchResultRow(
                                    book = book,
                                    isArabic = isArabic,
                                    onClick = { onBookClick(book) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Daily Streak & 2026 Wrapped banner
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1E1705), Color(0xFF2C220E))
                            )
                        )
                        .border(1.dp, KhiterGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .clickable { onOpenWrapped() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(KhiterGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = KhiterGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "سلسلة القراءة: 18 يوماً متواصلاً 🔥" else "Reading Streak: 18 Days 🔥",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = KhiterGoldLight
                            )
                            Text(
                                text = if (isArabic) "اكتشف حصاد قراءاتك السنوي 2026" else "View your 2026 Reading Wrapped & Goals",
                                fontSize = 11.sp,
                                color = KhiterTextSecondary
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Wrapped",
                        tint = KhiterGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Cloud Multi-Device Sync Quick Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF121B2F), Color(0xFF1B2642))
                            )
                        )
                        .border(1.dp, KhiterGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable { onOpenSyncSheet() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(KhiterGold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Sync",
                                tint = KhiterGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "المزامنة السحابية والنقل الفوري بين الهواتف 📲" else "Cloud Sync & Multi-Device Transfer 📲",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = KhiterGoldLight
                            )
                            Text(
                                text = if (isArabic) "مزامنة الكتب المرفوعة بين أجهزتك أو استيرادها بكود سريع" else "Sync uploaded books across phones or import with quick code",
                                fontSize = 10.5.sp,
                                color = KhiterTextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(KhiterGold)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isArabic) "مزامنة 🔄" else "Sync 🔄",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }

            // Dedicated Uploaded Books Section (Saved Permanently in Home)
            val initialCatalogIds = setOf(
                "muallaqat_1", "sunlit_kingdom_2", "expanse_leviathan_3", "muqaddimah_4",
                "atomic_habits_5", "gibran_prophet_6", "alchemist_7", "les_miserables_8"
            )
            val uploadedBooks = books.filter { it.id !in initialCatalogIds }

            if (uploadedBooks.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "كتب مرفوعة من قراء المجتمع 🌐" else "Community Uploaded Books 🌐",
                                    fontFamily = KhiterSerif,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterTextPrimary
                                )
                                Text(
                                    text = if (isArabic) "متاحة لجميع القراء بصورها وتقييماتها" else "Visible to all readers with covers & ratings",
                                    fontSize = 11.sp,
                                    color = KhiterTextSecondary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "عرض الكل (${uploadedBooks.size})" else "See All (${uploadedBooks.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterGold,
                                    modifier = Modifier.clickable { showAllCommunityUploadsSheet = true }
                                )
                                Text(
                                    text = if (isArabic) "+ رفع" else "+ Upload",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterGoldLight,
                                    modifier = Modifier.clickable { onOpenUploadSheet() }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(uploadedBooks) { book ->
                                Box(
                                    modifier = Modifier
                                        .width(260.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(KhiterDarkCard)
                                        .border(1.dp, KhiterGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                        .clickable { onBookClick(book) }
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Book Cover Image Box
                                        Box(
                                            modifier = Modifier
                                                .size(width = 75.dp, height = 110.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(KhiterDarkSurfaceElevated)
                                                .border(1.dp, KhiterDarkBorder, RoundedCornerShape(8.dp))
                                        ) {
                                            AsyncImage(
                                                model = if (book.coverUrl.startsWith("/")) java.io.File(book.coverUrl) else book.coverUrl,
                                                contentDescription = book.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.matchParentSize()
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(KhiterEmerald.copy(alpha = 0.2f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "كتاب قراء ✓" else "Community ✓",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = KhiterEmerald
                                                    )
                                                }

                                                Text(
                                                    text = book.format,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KhiterGold
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                                                fontFamily = KhiterSerif,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = KhiterTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                                                fontSize = 11.sp,
                                                color = KhiterGoldLight,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = KhiterGold,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${book.rating} (${book.reviewsCount})",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KhiterGold
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Button(
                                                    onClick = { onBookClick(book) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = KhiterGold,
                                                        contentColor = Color.Black
                                                    ),
                                                    shape = RoundedCornerShape(6.dp),
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                    modifier = Modifier.weight(1f).height(30.dp)
                                                ) {
                                                    Text(
                                                        text = if (isArabic) "اقرأ" else "Read",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                if (book.audioDurationMinutes > 0 || book.audioUrl.isNotBlank()) {
                                                    Button(
                                                        onClick = { onBookClick(book) },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = Color(0xFF1E2845),
                                                            contentColor = KhiterGold
                                                        ),
                                                        shape = RoundedCornerShape(6.dp),
                                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                                        modifier = Modifier.weight(1f).height(30.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isArabic) "استمع 🎧" else "Listen 🎧",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF1B233A), Color(0xFF131A2E))))
                            .border(1.dp, KhiterGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .clickable { onOpenUploadSheet() }
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(KhiterGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = null,
                                        tint = KhiterGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "رفع كتاب PDF أو صوتي من الهاتف 📤" else "Upload Local PDF or Audio Book 📤",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KhiterGoldLight
                                    )
                                    Text(
                                        text = if (isArabic) "يبقى محفوظاً في تطبيقك للقراءة والاستماع بأي وقت" else "Saved permanently in Home for offline reading & listening",
                                        fontSize = 11.sp,
                                        color = KhiterTextSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = { onOpenUploadSheet() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KhiterGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "رفع الآن" else "Upload",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Featured Reads Section (matching Screenshot 4)
            item {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "مختارات مميزة" else "Featured Reads",
                            fontFamily = KhiterSerif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterTextPrimary
                        )

                        Text(
                            text = if (isArabic) "عرض الكل" else "SEE ALL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterGold,
                            modifier = Modifier.clickable { showAllCategoriesSheet = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(featuredBooks) { book ->
                            FeaturedHeroCard(
                                book = book,
                                isArabic = isArabic,
                                onClick = { onBookClick(book) }
                            )
                        }
                    }
                }
            }

            // Continue Reading Section (matching Screenshot 4)
            val activeContinueList = if (continueReadingList.isNotEmpty()) continueReadingList else books.filter { it.percentRead > 0 }
            if (activeContinueList.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(top = 22.dp)) {
                        Text(
                            text = if (isArabic) "متابعة القراءة" else "Continue Reading",
                            fontFamily = KhiterSerif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterTextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        activeContinueList.take(2).forEach { book ->
                            ContinueReadingCard(
                                book = book,
                                isArabic = isArabic,
                                onClick = { onBookClick(book) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Explore Categories Grid (matching Screenshot 4)
            item {
                Column(modifier = Modifier.padding(top = 22.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "استكشف التصنيفات" else "Explore Categories",
                            fontFamily = KhiterSerif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterTextPrimary
                        )

                        Text(
                            text = if (isArabic) "30+ تصنيف" else "30+ Genres",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterGold,
                            modifier = Modifier.clickable { showAllCategoriesSheet = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Hero Category Banner (Fiction 12,400+ titles)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KhiterDarkCard)
                            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
                            .clickable { onCategoryClick("Fiction") }
                            .testTag("category_hero_fiction")
                    ) {
                        AsyncImage(
                            model = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?q=80&w=800&auto=format&fit=crop",
                            contentDescription = "Fiction",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xCC0A0E1A))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = if (isArabic) "الروايات والخيال العالمي" else "Fiction",
                                fontFamily = KhiterSerif,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (isArabic) "+12,400 عنوان رقمي" else "12,400+ titles",
                                fontSize = 11.sp,
                                color = KhiterGoldLight,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2x2 Category Grid (Islamic Studies, Science, Business, Arabic Poetry)
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryGridCard(
                                title = if (isArabic) "الدراسات الإسلامية" else "Islamic Studies",
                                icon = Icons.Default.MenuBook,
                                backgroundColor = Color(0xFF132B24),
                                iconColor = KhiterEmerald,
                                onClick = { onCategoryClick("Islamic Studies & Quran Tafsir") },
                                modifier = Modifier.weight(1f)
                            )
                            CategoryGridCard(
                                title = if (isArabic) "العلوم والتكنولوجيا" else "Science",
                                icon = Icons.Default.Science,
                                backgroundColor = Color(0xFF161F33),
                                iconColor = KhiterBlue,
                                onClick = { onCategoryClick("Science & Technology") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryGridCard(
                                title = if (isArabic) "الأعمال والاستثمار" else "Business",
                                icon = Icons.Default.ShowChart,
                                backgroundColor = Color(0xFF262C38),
                                iconColor = Color(0xFFADB8CC),
                                onClick = { onCategoryClick("Business & Finance") },
                                modifier = Modifier.weight(1f)
                            )
                            CategoryGridCard(
                                title = if (isArabic) "الشعر العربي" else "Arabic Poetry",
                                icon = Icons.Default.AutoStories,
                                backgroundColor = KhiterAmber,
                                iconColor = Color(0xFF2A1A04),
                                textColor = Color(0xFF2A1A04),
                                onClick = { onCategoryClick("Arabic Poetry") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Top Arabic Masterpieces Row
            item {
                Column(modifier = Modifier.padding(top = 24.dp)) {
                    Text(
                        text = if (isArabic) "روائع التراث والأدب العربي" else "Arabic Masterpieces",
                        fontFamily = KhiterSerif,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterTextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(books.filter { it.language == "ar" || it.category.contains("Arabic") }) { book ->
                            BookCoverCard(
                                book = book,
                                isArabic = isArabic,
                                onClick = { onBookClick(book) }
                            )
                        }
                    }
                }
            }

            // Audiobooks & Whispersync Row
            if (audioBooks.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(top = 24.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Headphones,
                                    contentDescription = "Audiobooks",
                                    tint = KhiterGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "الكتب الصوتية و Whispersync" else "Audiobooks & Whispersync",
                                    fontFamily = KhiterSerif,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterTextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(audioBooks) { book ->
                                BookCoverCard(
                                    book = book,
                                    isArabic = isArabic,
                                    onClick = { onBookClick(book) }
                                )
                            }
                        }
                    }
                }
            }

            // Admin Quick Access Banner (Part 3 & 4 Enterprise Dashboard)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(KhiterDarkSurfaceElevated)
                        .border(1.dp, KhiterGold.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .clickable { onOpenAdmin() }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(KhiterGold.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Admin System",
                                    tint = KhiterGold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "لوحة إدارة المكتبة ونظام الرفع بالذكاء الاصطناعي" else "Enterprise Library Admin & Ingestion",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isArabic) "إدارة 2.4 مليون كتاب، جلب من Open Library، وفهرسة PDF" else "Manage 2.4M titles, Open Library ingest & AI cataloging",
                                    fontSize = 11.sp,
                                    color = KhiterTextSecondary
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Admin",
                            tint = KhiterGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // 30+ Categories Bottom Sheet
    if (showAllCategoriesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllCategoriesSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = KhiterDarkSurface,
            contentColor = KhiterTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (isArabic) "جميع أقسام وتصنيفات الكتب (30+)" else "All Categories & Disciplines (30+)",
                    fontFamily = KhiterSerif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold,
                    modifier = Modifier.padding(bottom = 14.dp)
                )

                LazyColumn(
                    modifier = Modifier.height(400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(InitialCatalog.allCategories) { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(KhiterDarkCard)
                                .clickable {
                                    showAllCategoriesSheet = false
                                    onCategoryClick(category)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category,
                                fontSize = 14.sp,
                                color = KhiterTextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = KhiterGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // All Community Uploaded Books Bottom Sheet
    if (showAllCommunityUploadsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllCommunityUploadsSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = KhiterDarkSurface,
            contentColor = KhiterTextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isArabic) "جميع الكتب المرفوعة من القراء 📚" else "All Community Uploaded Books 📚",
                            fontFamily = KhiterSerif,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterGold
                        )
                        Text(
                            text = if (isArabic) "مكتبة المشاركة من مختلف مستخدمي التطبيق بصورها وتقييماتها" else "Shared library from app users with covers and ratings",
                            fontSize = 11.sp,
                            color = KhiterTextSecondary
                        )
                    }

                    Text(
                        text = if (isArabic) "+ رفع جديد" else "+ Upload New",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterGold,
                        modifier = Modifier.clickable {
                            showAllCommunityUploadsSheet = false
                            onOpenUploadSheet()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val allUploaded = books.filter {
                    it.id.startsWith("local_") || it.id.startsWith("user_upload_") ||
                    it.id.startsWith("admin_upload_") || it.subCategory.contains("المرفوعة") ||
                    it.subCategory.contains("Uploaded") || it.publisher.contains("مكتبة الهاتف") ||
                    it.publisher.contains("Personal Library") || it.publisher.contains("القراء") ||
                    it.category.contains("Community")
                }

                LazyColumn(
                    modifier = Modifier.height(480.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(allUploaded) { book ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(KhiterDarkCard)
                                .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    showAllCommunityUploadsSheet = false
                                    onBookClick(book)
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 55.dp, height = 80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(KhiterDarkSurfaceElevated)
                            ) {
                                AsyncImage(
                                    model = if (book.coverUrl.startsWith("/")) java.io.File(book.coverUrl) else book.coverUrl,
                                    contentDescription = book.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = book.format,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KhiterGold
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = KhiterGold,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "${book.rating} (${book.reviewsCount})",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KhiterGold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                                    fontFamily = KhiterSerif,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                                    fontSize = 11.sp,
                                    color = KhiterTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = {
                                            showAllCommunityUploadsSheet = false
                                            onBookClick(book)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = KhiterGold,
                                            contentColor = Color.Black
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) "قراءة الآن" else "Read Now",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (book.audioDurationMinutes > 0 || book.audioUrl.isNotBlank()) {
                                        Button(
                                            onClick = {
                                                showAllCommunityUploadsSheet = false
                                                onBookClick(book)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF1E2845),
                                                contentColor = KhiterGold
                                            ),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text(
                                                text = if (isArabic) "استماع 🎧" else "Listen 🎧",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Barcode / ISBN Scanner Simulation Dialog
    if (showBarcodeDialog) {
        AlertDialog(
            onDismissRequest = { showBarcodeDialog = false },
            title = {
                Text(
                    text = if (isArabic) "ماسح الباركود و ISBN" else "ISBN & Cover Scanner",
                    fontFamily = KhiterSerif,
                    color = KhiterGold
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(2.dp, KhiterGold, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) "وجه الكاميرا نحو باركود الكتاب" else "Align ISBN Barcode inside the frame",
                            color = KhiterTextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Scanned ISBN: 978-977-1234-56-1",
                        fontSize = 12.sp,
                        color = KhiterGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBarcodeDialog = false
                        onSearchQueryChange("Mu'allaqat")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                ) {
                    Text(if (isArabic) "بحث عن الكتاب" else "Lookup Book")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBarcodeDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel", color = KhiterTextSecondary)
                }
            },
            containerColor = KhiterDarkSurface,
            textContentColor = KhiterTextPrimary
        )
    }

    // Voice Search Simulation Dialog
    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            title = {
                Text(
                    text = if (isArabic) "البحث الصوتي الذكي" else "AI Voice Search",
                    fontFamily = KhiterSerif,
                    color = KhiterGold
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(KhiterGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = KhiterGold,
                            modifier = Modifier.size(60.dp),
                            strokeWidth = 3.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isArabic) "تحدث الآن... (مثال: 'ابحث عن مقدمة ابن خلدون')" else "Listening... (e.g. 'Search for Dune or Arabic Poetry')",
                        color = KhiterTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showVoiceDialog = false
                        onSearchQueryChange("Ibn Khaldun")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                ) {
                    Text(if (isArabic) "استخراج النص" else "Process Voice")
                }
            },
            dismissButton = {
                TextButton(onClick = { showVoiceDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel", color = KhiterTextSecondary)
                }
            },
            containerColor = KhiterDarkSurface,
            textContentColor = KhiterTextPrimary
        )
    }
}

@Composable
private fun FeaturedHeroCard(
    book: Book,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .width(220.dp)
                .height(300.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(KhiterDarkCard)
                .border(1.dp, KhiterDarkBorder, RoundedCornerShape(16.dp))
        ) {
            AsyncImage(
                model = resolveBookCoverModel(book.coverUrl),
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Gradient overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xE60A0E1A))
                        )
                    )
            )

            // Top Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(KhiterGold)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (book.isPremium) "PLUS" else "FEATURED",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = KhiterGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${book.rating}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Bottom Book Title & Author
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                    fontFamily = KhiterSerif,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                    fontSize = 12.sp,
                    color = KhiterGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    book: Book,
    isArabic: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White) // High contrast clean card matching Screenshot 4
            .border(1.dp, Color(0xFFE2E4EB), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 60.dp, height = 85.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(KhiterDarkCard)
        ) {
            AsyncImage(
                model = resolveBookCoverModel(book.coverUrl),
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
                color = Color(0xFF11141D),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                fontSize = 12.sp,
                color = Color(0xFF677085),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                LinearProgressIndicator(
                    progress = { (book.percentRead / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.5.dp)),
                    color = Color.Black,
                    trackColor = Color(0xFFE2E4EB)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "${book.percentRead}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF11141D)
                )
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    title: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White
) {
    Box(
        modifier = modifier
            .height(105.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconColor.copy(alpha = 0.35f),
            modifier = Modifier
                .size(46.dp)
                .align(Alignment.CenterEnd)
        )

        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = title,
                fontFamily = KhiterSerif,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun SearchResultRow(
    book: Book,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KhiterDarkCard)
            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 66.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(KhiterDarkBackground)
        ) {
            AsyncImage(
                model = resolveBookCoverModel(book.coverUrl),
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                fontFamily = KhiterSerif,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                fontSize = 12.sp,
                color = KhiterTextSecondary,
                maxLines = 1
            )
            Text(
                text = "${book.category} • ${book.pageCount} pages",
                fontSize = 10.sp,
                color = KhiterGold,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open",
            tint = KhiterGold,
            modifier = Modifier.size(16.dp)
        )
    }
}
