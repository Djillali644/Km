package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Book
import com.example.util.PdfManager
import kotlinx.coroutines.launch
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
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary
import com.example.ui.viewmodel.AdminUploadState

@Composable
fun AdminDashboardScreen(
    catalogBooks: List<Book>,
    adminState: AdminUploadState,
    onBack: () -> Unit,
    onSearchOnline: (String) -> Unit,
    onlineResults: List<Book>,
    isSearchingOnline: Boolean,
    onImportBook: (Book) -> Unit,
    onTriggerAiAnalysis: (title: String, rawText: String) -> Unit,
    onPublishBook: (title: String, author: String, category: String, isArabic: Boolean) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var uploadTitle by remember { mutableStateOf("") }
    var uploadAuthor by remember { mutableStateOf("") }
    var uploadCategory by remember { mutableStateOf("Arabic Classical Literature") }
    var uploadRawText by remember { mutableStateOf("") }
    var onlineSearchQuery by remember { mutableStateOf("") }

    var adminCoverUri by remember { mutableStateOf<Uri?>(null) }
    var adminPdfUri by remember { mutableStateOf<Uri?>(null) }
    var adminPdfName by remember { mutableStateOf("") }
    var adminAudioUri by remember { mutableStateOf<Uri?>(null) }
    var adminAudioName by remember { mutableStateOf("") }
    var adminM3u8Url by remember { mutableStateOf("") }

    val adminImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        adminCoverUri = uri
    }

    val adminPdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            adminPdfUri = uri
            val name = PdfManager.getFileNameFromUri(context, uri)
            adminPdfName = name
            if (uploadTitle.isBlank()) {
                uploadTitle = name.substringBeforeLast(".")
            }
        }
    }

    val adminAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            adminAudioUri = uri
            val name = PdfManager.getFileNameFromUri(context, uri)
            adminAudioName = name
            if (uploadTitle.isBlank()) {
                uploadTitle = name.substringBeforeLast(".")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = KhiterTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = if (isArabic) "لوحة إدارة المكتبة الرقمية" else "Enterprise Library Admin",
                        fontFamily = KhiterSerif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterGold
                    )
                    Text(
                        text = "Global Ingest & AI Processing Pipeline",
                        fontSize = 11.sp,
                        color = KhiterTextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(KhiterEmerald.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("API Online", fontSize = 10.sp, color = KhiterEmerald, fontWeight = FontWeight.Bold)
            }
        }

        // Dashboard Metrics (Total Titles, API Ingested, Storage, AI Vectorized)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminMetricCard(
                title = "Catalog",
                value = "${catalogBooks.size} Titles",
                color = KhiterGold,
                modifier = Modifier.weight(1f)
            )
            AdminMetricCard(
                title = "Global Index",
                value = "2.4M OpenLib",
                color = KhiterBlue,
                modifier = Modifier.weight(1f)
            )
            AdminMetricCard(
                title = "AI Embeddings",
                value = "100% Vector",
                color = KhiterEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        // Tabs: Live Ingest & Import / PDF & AI Upload / Catalog Table
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = KhiterDarkSurface,
            contentColor = KhiterGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = KhiterGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(if (isArabic) "جلب من Open Library" else "OpenLib Ingest", fontSize = 12.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(if (isArabic) "رفع وفهرسة بالذكاء الاصطناعي" else "AI PDF Upload", fontSize = 12.sp) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(if (isArabic) "جدول العناوين" else "Active Catalog", fontSize = 12.sp) }
            )
        }

        if (selectedTab == 0) {
            // Live Open Library API Ingestion
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isArabic) "البحث والاستيراد المباشر من قاعدة بيانات Open Library العالمية" else "Search & Import Live from Global Open Library API",
                    fontSize = 13.sp,
                    color = KhiterTextSecondary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = onlineSearchQuery,
                        onValueChange = {
                            onlineSearchQuery = it
                            if (it.length >= 3) onSearchOnline(it)
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("e.g. Shakespeare, Arabic, Science...", fontSize = 13.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = KhiterGold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KhiterDarkCard,
                            unfocusedContainerColor = KhiterDarkCard,
                            focusedBorderColor = KhiterGold,
                            unfocusedBorderColor = KhiterDarkBorder,
                            focusedTextColor = KhiterTextPrimary,
                            unfocusedTextColor = KhiterTextPrimary
                        )
                    )

                    Button(
                        onClick = { onSearchOnline(onlineSearchQuery) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                    ) {
                        Text(if (isArabic) "بحث" else "Fetch")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isSearchingOnline) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = KhiterGold)
                    }
                } else if (onlineResults.isNotEmpty()) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(onlineResults) { book ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(KhiterDarkCard)
                                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = book.title, fontFamily = KhiterSerif, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = KhiterTextPrimary)
                                    Text(text = book.author, fontSize = 12.sp, color = KhiterGoldDark)
                                    Text(text = "${book.category} • ISBN: ${book.isbn}", fontSize = 10.sp, color = KhiterTextMuted)
                                }

                                Button(
                                    onClick = { onImportBook(book) },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = KhiterEmerald, contentColor = Color.White)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isArabic) "استيراد" else "Ingest", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("Type a query above to query millions of global book records live.", color = KhiterTextMuted, fontSize = 12.sp)
                    }
                }
            }
        } else if (selectedTab == 1) {
            // PDF & AI Auto-cataloger
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = if (isArabic) "رفع وتصنيف الكتب والمخطوطات من الهاتف (صورة + عنوان + مؤلف + PDF)" else "Direct Upload & AI Ingest: Image, Title, Author & PDF",
                        fontFamily = KhiterSerif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterGold
                    )
                }

                // 1. Cover Image Picker Card
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(KhiterDarkCard)
                            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                            .clickable { adminImagePicker.launch("image/*") }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 60.dp, height = 80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(KhiterDarkSurfaceElevated)
                                .border(1.dp, if (adminCoverUri != null) KhiterGold else KhiterDarkBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (adminCoverUri != null) {
                                AsyncImage(
                                    model = adminCoverUri,
                                    contentDescription = "Cover",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = KhiterGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (adminCoverUri != null) (if (isArabic) "تم اختيار صورة الغلاف ✓" else "Cover Image Selected ✓") else (if (isArabic) "اختيار صورة غلاف الكتاب" else "Pick Book Cover Image"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (adminCoverUri != null) KhiterEmerald else KhiterTextPrimary
                            )
                            Text(
                                text = if (isArabic) "اضغط لاختيار صورة من معرض الهاتف" else "Tap to choose cover image from gallery",
                                fontSize = 11.sp,
                                color = KhiterTextSecondary
                            )
                        }

                        Button(
                            onClick = { adminImagePicker.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = KhiterGold.copy(alpha = 0.2f), contentColor = KhiterGold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(if (isArabic) "تصفح" else "Browse", fontSize = 11.sp)
                        }
                    }
                }

                // 2. Title & Author fields
                item {
                    OutlinedTextField(
                        value = uploadTitle,
                        onValueChange = { uploadTitle = it },
                        label = { Text(if (isArabic) "عنوان / اسم الكتاب *" else "Book Title *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KhiterDarkCard,
                            unfocusedContainerColor = KhiterDarkCard,
                            focusedBorderColor = KhiterGold,
                            unfocusedBorderColor = KhiterDarkBorder,
                            focusedTextColor = KhiterTextPrimary,
                            unfocusedTextColor = KhiterTextPrimary
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = uploadAuthor,
                        onValueChange = { uploadAuthor = it },
                        label = { Text(if (isArabic) "اسم الكاتب / المؤلف *" else "Author Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KhiterDarkCard,
                            unfocusedContainerColor = KhiterDarkCard,
                            focusedBorderColor = KhiterGold,
                            unfocusedBorderColor = KhiterDarkBorder,
                            focusedTextColor = KhiterTextPrimary,
                            unfocusedTextColor = KhiterTextPrimary
                        )
                    )
                }

                // 3. PDF Document Picker Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (adminPdfUri != null) Color(0xFF1E2845) else KhiterDarkCard)
                            .border(1.dp, if (adminPdfUri != null) KhiterGold else KhiterDarkBorder, RoundedCornerShape(12.dp))
                            .clickable { adminPdfPicker.launch("application/pdf") }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (adminPdfUri != null) Color(0xFFBA1A1A) else KhiterDarkSurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (adminPdfUri != null) {
                                        Text(
                                            text = adminPdfName.ifBlank { "document.pdf" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KhiterGoldLight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isArabic) "ملف PDF محدد وجاهز ✓" else "PDF Document Attached ✓",
                                            fontSize = 11.sp,
                                            color = KhiterEmerald
                                        )
                                    } else {
                                        Text(
                                            text = if (isArabic) "اختيار ملف PDF من الهاتف" else "Select PDF File from Phone",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KhiterTextPrimary
                                        )
                                        Text(
                                            text = if (isArabic) "انقر لتصفح الذاكرة واختيار ملف الكتاب" else "Browse device documents",
                                            fontSize = 11.sp,
                                            color = KhiterTextSecondary
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { adminPdfPicker.launch("application/pdf") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (adminPdfUri != null) KhiterEmerald else KhiterGold,
                                    contentColor = if (adminPdfUri != null) Color.White else Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (adminPdfUri != null) (if (isArabic) "تغيير" else "Change") else (if (isArabic) "اختيار PDF" else "Pick PDF"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 4. Audio / M3U8 File Picker Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (adminAudioUri != null || adminM3u8Url.isNotBlank()) Color(0xFF1E2845) else KhiterDarkCard)
                            .border(1.dp, if (adminAudioUri != null || adminM3u8Url.isNotBlank()) KhiterGold else KhiterDarkBorder, RoundedCornerShape(12.dp))
                            .clickable { adminAudioPicker.launch("*/*") }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (adminAudioUri != null || adminM3u8Url.isNotBlank()) KhiterGold.copy(alpha = 0.2f) else KhiterDarkSurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = null,
                                        tint = KhiterGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (adminAudioUri != null) {
                                        Text(
                                            text = adminAudioName.ifBlank { "audio_track.m3u8" },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KhiterGoldLight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isArabic) "ملف صوتي / m3u8 مرفق بنجاح ✓" else "Audio / M3U8 File Attached ✓",
                                            fontSize = 11.sp,
                                            color = KhiterEmerald
                                        )
                                    } else {
                                        Text(
                                            text = if (isArabic) "اختيار ملف صوتي / m3u8 من الهاتف" else "Select Audio / .m3u8 File from Phone",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = KhiterTextPrimary
                                        )
                                        Text(
                                            text = if (isArabic) "يدعم mp3, m3u8, m4a, aac, wav" else "Supports mp3, m3u8, m4a, aac, wav",
                                            fontSize = 11.sp,
                                            color = KhiterTextSecondary
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { adminAudioPicker.launch("*/*") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (adminAudioUri != null) KhiterEmerald else KhiterGold.copy(alpha = 0.2f),
                                    contentColor = if (adminAudioUri != null) Color.White else KhiterGold
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (adminAudioUri != null) (if (isArabic) "تغيير" else "Change") else (if (isArabic) "اختر ملف" else "Pick Audio"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = adminM3u8Url,
                        onValueChange = { adminM3u8Url = it },
                        label = { Text(if (isArabic) "أو أدخل رابط بث M3U8 (اختياري)" else "Or Enter M3U8 Stream URL") },
                        placeholder = { Text("https://example.com/stream.m3u8") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KhiterDarkCard,
                            unfocusedContainerColor = KhiterDarkCard,
                            focusedBorderColor = KhiterGold,
                            unfocusedBorderColor = KhiterDarkBorder,
                            focusedTextColor = KhiterTextPrimary,
                            unfocusedTextColor = KhiterTextPrimary
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = uploadRawText,
                        onValueChange = { uploadRawText = it },
                        label = { Text(if (isArabic) "مقتطف / نبذة عن الكتاب (اختياري للتحليل الذكي)" else "Sample Text / Extract for OCR Analysis") },
                        placeholder = { Text(if (isArabic) "ألصق مقدمة أو نبذة للتصنيف الآلي الذكي..." else "Paste introduction or excerpt for AI categorization...") },
                        modifier = Modifier.fillMaxWidth().height(90.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KhiterDarkCard,
                            unfocusedContainerColor = KhiterDarkCard,
                            focusedBorderColor = KhiterGold,
                            unfocusedBorderColor = KhiterDarkBorder,
                            focusedTextColor = KhiterTextPrimary,
                            unfocusedTextColor = KhiterTextPrimary
                        )
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onTriggerAiAnalysis(uploadTitle, uploadRawText) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KhiterGoldDark, contentColor = Color.White)
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isArabic) "تحليل ذكي" else "AI Pipeline", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val bookId = "admin_upload_${System.currentTimeMillis()}"
                                scope.launch {
                                    var finalCover = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
                                    adminCoverUri?.let { uri ->
                                        val f = PdfManager.saveCoverImageFromUri(context, bookId, uri)
                                        if (f != null) finalCover = f.absolutePath
                                    }
                                    val savedPdf = adminPdfUri?.let { uri ->
                                        PdfManager.savePdfFromUri(context, bookId, uri)
                                    }
                                    val savedAudio = adminAudioUri?.let { uri ->
                                        PdfManager.saveAudioFileFromUri(context, bookId, uri, adminAudioName)
                                    }
                                    val finalAudioPath = savedAudio?.absolutePath ?: adminM3u8Url.trim()
                                    val pages = if (savedPdf != null) PdfManager.getPdfPageCount(savedPdf) else 120
                                    val newBook = Book(
                                        id = bookId,
                                        title = uploadTitle.ifBlank { "Untitled" },
                                        titleArabic = if (isArabic) uploadTitle else "",
                                        author = uploadAuthor.ifBlank { "Admin" },
                                        coverUrl = finalCover,
                                        category = uploadCategory,
                                        description = "Uploaded via Enterprise Admin panel.",
                                        rating = 5.0,
                                        reviewsCount = 1,
                                        pageCount = pages,
                                        language = if (isArabic) "ar" else "en",
                                        format = if (finalAudioPath.isNotBlank() && savedPdf == null) "AUDIOBOOK" else "PDF",
                                        isDownloaded = true,
                                        audioDurationMinutes = if (finalAudioPath.isNotBlank()) 60 else 0,
                                        audioUrl = finalAudioPath,
                                        narrator = if (finalAudioPath.isNotBlank()) (if (isArabic) "تسجيل كتاب صوتی/M3U8" else "M3U8 Stream") else "",
                                        contentSample = "Uploaded manuscript successfully processed."
                                    )
                                    if (savedPdf == null) {
                                        PdfManager.createSamplePdfFile(context, newBook)
                                    }
                                    onImportBook(newBook)
                                    uploadTitle = ""
                                    uploadAuthor = ""
                                    uploadRawText = ""
                                    adminCoverUri = null
                                    adminPdfUri = null
                                    adminPdfName = ""
                                    adminAudioUri = null
                                    adminAudioName = ""
                                    adminM3u8Url = ""
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = uploadTitle.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = KhiterEmerald, contentColor = Color.White)
                        ) {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isArabic) "نشر الكتاب فوراً" else "Publish Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                if (adminState.isProcessingAi || adminState.uploadProgress > 0f) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(KhiterDarkSurfaceElevated)
                                .padding(14.dp)
                        ) {
                            Text("AI Pipeline Progress: ${(adminState.uploadProgress * 100).toInt()}%", fontSize = 12.sp, color = KhiterGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { adminState.uploadProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = KhiterGold,
                                trackColor = KhiterDarkBorder
                            )
                            if (adminState.uploadSuccess) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(adminState.aiGeneratedSummary, fontSize = 12.sp, color = Color.White)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Suggested Tags: ${adminState.aiSuggestedTags.joinToString(", ")}", fontSize = 11.sp, color = KhiterGoldLight)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { onPublishBook(uploadTitle, uploadAuthor, uploadCategory, true) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = KhiterEmerald, contentColor = Color.White)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isArabic) "نشر وإتاحة الكتاب في المتجر فوراً" else "Publish to Global Store")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Active Catalog Table
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(catalogBooks) { book ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(KhiterDarkCard)
                            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = book.title, fontFamily = KhiterSerif, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = KhiterTextPrimary)
                            Text(text = "${book.author} • ${book.category} • ${book.format}", fontSize = 11.sp, color = KhiterTextSecondary)
                        }
                        Text(text = if (book.price == 0.0) "FREE" else "$${book.price}", color = KhiterGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(KhiterDarkCard)
            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(text = title, fontSize = 10.sp, color = KhiterTextMuted)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.padding(top = 2.dp))
    }
}
