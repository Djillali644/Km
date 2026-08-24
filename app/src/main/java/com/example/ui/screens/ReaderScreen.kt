package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import com.example.ui.viewmodel.AudiobookState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Book
import com.example.ui.components.KhiterPdfViewer
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.ReaderDarkBg
import com.example.ui.theme.ReaderDarkSecondary
import com.example.ui.theme.ReaderDarkText
import com.example.ui.theme.ReaderLightBg
import com.example.ui.theme.ReaderLightSecondary
import com.example.ui.theme.ReaderLightText
import com.example.ui.theme.ReaderMidnightBg
import com.example.ui.theme.ReaderMidnightText
import com.example.ui.theme.ReaderSepiaBg
import com.example.ui.theme.ReaderSepiaSecondary
import com.example.ui.theme.ReaderSepiaText
import com.example.ui.viewmodel.ReaderSettings
import com.example.ui.viewmodel.ReaderThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    book: Book,
    settings: ReaderSettings,
    onBack: () -> Unit,
    onProgressChange: (page: Int, totalPages: Int) -> Unit,
    onThemeChange: (ReaderThemeMode) -> Unit,
    onFontSizeChange: (delta: Int) -> Unit,
    onOpenAudiobook: () -> Unit,
    audiobookState: AudiobookState = AudiobookState(),
    onTogglePlay: () -> Unit = {},
    onSeek: (seconds: Int) -> Unit = {},
    onSpeedChange: (Float) -> Unit = {},
    isArabicUI: Boolean,
    modifier: Modifier = Modifier
) {
    var isBookmarked by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showTocSheet by remember { mutableStateOf(false) }
    var showPageJumpDialog by remember { mutableStateOf(false) }
    var showDictionaryDialog by remember { mutableStateOf<String?>(null) }
    var pageInputText by remember { mutableStateOf("") }
    var showSimultaneousAudioBar by remember { mutableStateOf(book.audioUrl.isNotBlank() || book.audioDurationMinutes > 0) }

    // Whether PDF Viewer mode is currently active
    val isDefaultPdf = book.format.equals("PDF", ignoreCase = true)
    var isPdfMode by remember(book.id) { mutableStateOf(isDefaultPdf) }
    var totalPdfPages by remember { mutableIntStateOf(4) }
    var currentPage by remember {
        mutableIntStateOf(
            if (book.currentPage > 0) book.currentPage else if (isDefaultPdf) 1 else 245
        )
    }
    val totalPages = if (isPdfMode) totalPdfPages else if (book.pageCount > 0) book.pageCount else 300
    var isSpeaking by remember { mutableStateOf(false) }

    // Color schemes based on ReaderThemeMode
    val (bgColor, textColor, secondaryColor) = when (settings.themeMode) {
        ReaderThemeMode.SEPIA -> Triple(ReaderSepiaBg, ReaderSepiaText, ReaderSepiaSecondary)
        ReaderThemeMode.DARK -> Triple(ReaderDarkBg, ReaderDarkText, ReaderDarkSecondary)
        ReaderThemeMode.LIGHT -> Triple(ReaderLightBg, ReaderLightText, ReaderLightSecondary)
        ReaderThemeMode.MIDNIGHT -> Triple(ReaderMidnightBg, ReaderMidnightText, Color.Gray)
    }

    val percentRead = if (totalPages > 0) ((currentPage.toFloat() / totalPages) * 100).toInt().coerceIn(0, 100) else 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isPdfMode) Color(0xFF0F1424) else bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("reader_screen_container")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar in Reader
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isPdfMode) Color(0xFF141A2E) else bgColor)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isPdfMode) Color.White else textColor
                    )
                }

                // Title & Mode Switcher Pill
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = if (isArabicUI && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                        fontFamily = KhiterSerif,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPdfMode) Color.White else textColor,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // PDF vs EPUB Mode Switcher
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isPdfMode) Color(0xFF1E2845) else secondaryColor.copy(alpha = 0.15f))
                            .border(1.dp, KhiterGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isPdfMode) Color(0xFFBA1A1A) else Color.Transparent)
                                .clickable { isPdfMode = true }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "📄 PDF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPdfMode) Color.White else if (isPdfMode) Color.LightGray else textColor.copy(alpha = 0.7f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (!isPdfMode) KhiterGoldDark else Color.Transparent)
                                .clickable { isPdfMode = false }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "📖 Text",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isPdfMode) Color.White else Color.LightGray
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (book.audioDurationMinutes > 0 || book.audioUrl.isNotBlank()) {
                        IconButton(onClick = { showSimultaneousAudioBar = !showSimultaneousAudioBar }) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = "Simultaneous Listening & Reading",
                                tint = if (showSimultaneousAudioBar) KhiterGold else if (isPdfMode) Color.White else textColor
                            )
                        }
                    }

                    IconButton(onClick = { isBookmarked = !isBookmarked }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) KhiterGold else if (isPdfMode) Color.White else textColor
                        )
                    }

                    if (!isPdfMode) {
                        IconButton(onClick = { isSpeaking = !isSpeaking }) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Text to Speech",
                                tint = if (isSpeaking) KhiterGold else textColor.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = if (isPdfMode) Color(0xFF263252) else secondaryColor.copy(alpha = 0.15f),
                thickness = 0.5.dp
            )

            // Content Area: PDF or Text / EPUB
            if (isPdfMode) {
                // PDF Viewer Content
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    KhiterPdfViewer(
                        book = book,
                        currentPageIndex = (currentPage - 1).coerceAtLeast(0),
                        onPageCountReady = { count ->
                            totalPdfPages = count
                        },
                        onPageChanged = { page, count ->
                            currentPage = page + 1
                            totalPdfPages = count
                            onProgressChange(currentPage, count)
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay Page navigation buttons
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                if (currentPage > 1) {
                                    currentPage--
                                    onProgressChange(currentPage, totalPdfPages)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black.copy(alpha = 0.7f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp),
                            enabled = currentPage > 1
                        ) {
                            Text(if (isArabicUI) "◀ السابق" else "◀ Prev", fontSize = 12.sp)
                        }

                        // Jump to Page dialog trigger button
                        Button(
                            onClick = { showPageJumpDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black.copy(alpha = 0.7f),
                                contentColor = KhiterGold
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Page $currentPage / $totalPdfPages", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (currentPage < totalPdfPages) {
                                currentPage++
                                onProgressChange(currentPage, totalPdfPages)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Black.copy(alpha = 0.7f),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        enabled = currentPage < totalPdfPages
                    ) {
                        Text(if (isArabicUI) "التالي ▶" else "Next ▶", fontSize = 12.sp)
                    }
                }
            }
        } else {
            // Text / EPUB Typography Area (Matching Screenshot 3)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ODE 1",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGoldDark,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Text(
                    text = if (book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                    fontFamily = KhiterSerif,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    modifier = Modifier.padding(bottom = 26.dp)
                )

                // Arabic Poetry Stanza 1 (with diacritics / Tashkeel)
                if (book.contentArabicSample.isNotBlank()) {
                    Text(
                        text = book.contentArabicSample,
                        fontFamily = FontFamily.Serif,
                        fontSize = (settings.fontSizeSp + 3).sp,
                        lineHeight = (settings.fontSizeSp * 2.1).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = { showDictionaryDialog = "الدَّخُول" }
                                )
                            }
                    )

                    Spacer(modifier = Modifier.height(28.dp))
                }

                // English Stanza 1
                val sampleText = if (book.contentSample.isNotBlank()) book.contentSample else "Stop, let us weep at the memory of a loved one and her dwelling at the edge of the twisted sands."
                Text(
                    text = sampleText,
                    fontFamily = KhiterSerif,
                    fontSize = settings.fontSizeSp.sp,
                    lineHeight = (settings.fontSizeSp * settings.lineSpacingMultiplier).sp,
                    fontWeight = FontWeight.Normal,
                    color = textColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = { showDictionaryDialog = "Haumal" }
                            )
                        }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(1.dp)
                        .background(secondaryColor.copy(alpha = 0.3f))
                )

                Spacer(modifier = Modifier.height(24.dp))

                // AI Synopsis commentary in-reader
                if (book.aiSummary.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(secondaryColor.copy(alpha = 0.08f))
                            .border(1.dp, secondaryColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "LITERARY CONTEXT & SCHOLARLY NOTES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = KhiterGoldDark,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = book.aiSummary,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = textColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Page Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = {
                            if (currentPage > 1) {
                                currentPage--
                                onProgressChange(currentPage, totalPages)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = secondaryColor.copy(alpha = 0.15f),
                            contentColor = textColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isArabicUI) "الصفحة السابقة" else "Previous Page", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (currentPage < totalPages) {
                                currentPage++
                                onProgressChange(currentPage, totalPages)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = secondaryColor.copy(alpha = 0.15f),
                            contentColor = textColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isArabicUI) "الصفحة التالية" else "Next Page", fontSize = 12.sp)
                    }
                }
            }
        }

        // Bottom Reader Bar (Matching Screenshot 3)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isPdfMode) Color(0xFF141A2E) else bgColor)
        ) {
            // Gold / Brown Progress indicator line
            LinearProgressIndicator(
                progress = { (percentRead / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = KhiterGoldDark,
                trackColor = secondaryColor.copy(alpha = 0.2f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { showTocSheet = true },
                    modifier = Modifier.testTag("reader_toc_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Table of Contents",
                        tint = if (isPdfMode) Color.White else textColor
                    )
                }

                // Progress Label: PAGE 245 OF 300 — 85% READ (Clickable for jump)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { showPageJumpDialog = true }
                ) {
                    Text(
                        text = "PAGE $currentPage OF $totalPages",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPdfMode) Color(0xFFCBD5E1) else secondaryColor,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "$percentRead% READ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KhiterGold
                    )
                }

                // "A" Format / Appearance Icon
                IconButton(
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier.testTag("reader_settings_button")
                ) {
                    Text(
                        text = "A",
                        fontFamily = KhiterSerif,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPdfMode) Color.White else textColor
                    )
                }
            }
        }
    }

    // Typography & Theme Bottom Sheet
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = ReaderDarkBg,
            contentColor = ReaderDarkText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text(
                    text = if (isArabicUI) "إعدادات القراءة والمظهر" else "Reading & Display Settings",
                    fontFamily = KhiterSerif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Theme Presets (Sepia, Dark, Light, Midnight)
                Text(
                    text = if (isArabicUI) "نمط الخلفية:" else "Theme Mode:",
                    fontSize = 12.sp,
                    color = ReaderDarkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionButton(
                        title = "Sepia",
                        bg = ReaderSepiaBg,
                        textColor = ReaderSepiaText,
                        isSelected = settings.themeMode == ReaderThemeMode.SEPIA,
                        onClick = { onThemeChange(ReaderThemeMode.SEPIA) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionButton(
                        title = "Dark",
                        bg = ReaderDarkBg,
                        textColor = ReaderDarkText,
                        isSelected = settings.themeMode == ReaderThemeMode.DARK,
                        onClick = { onThemeChange(ReaderThemeMode.DARK) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionButton(
                        title = "Light",
                        bg = ReaderLightBg,
                        textColor = ReaderLightText,
                        isSelected = settings.themeMode == ReaderThemeMode.LIGHT,
                        onClick = { onThemeChange(ReaderThemeMode.LIGHT) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionButton(
                        title = "OLED",
                        bg = Color.Black,
                        textColor = Color.White,
                        isSelected = settings.themeMode == ReaderThemeMode.MIDNIGHT,
                        onClick = { onThemeChange(ReaderThemeMode.MIDNIGHT) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Font Size Adjuster
                Text(
                    text = if (isArabicUI) "حجم الخط (${settings.fontSizeSp}sp):" else "Font Size (${settings.fontSizeSp}sp):",
                    fontSize = 12.sp,
                    color = ReaderDarkSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onFontSizeChange(-2) }) {
                        Text("A-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = KhiterGold)
                    }
                    Text(
                        text = "Aa Preview عينات النص",
                        fontSize = settings.fontSizeSp.sp,
                        color = Color.White
                    )
                    IconButton(onClick = { onFontSizeChange(2) }) {
                        Text("A+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = KhiterGold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Page Jump Dialog
    if (showPageJumpDialog) {
        AlertDialog(
            onDismissRequest = { showPageJumpDialog = false },
            title = {
                Text(
                    text = if (isArabicUI) "الانتقال إلى صفحة" else "Jump to Page",
                    fontFamily = KhiterSerif,
                    color = KhiterGold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isArabicUI) "أدخل رقم الصفحة بين 1 و $totalPages:" else "Enter page number between 1 and $totalPages:",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pageInputText,
                        onValueChange = { pageInputText = it },
                        placeholder = { Text("e.g. 1", color = Color.Gray) },
                        singleLine = true,
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = KhiterGold,
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = pageInputText.toIntOrNull()
                        if (target != null && target in 1..totalPages) {
                            currentPage = target
                            onProgressChange(currentPage, totalPages)
                        }
                        showPageJumpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                ) {
                    Text(if (isArabicUI) "انتقال" else "Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPageJumpDialog = false }) {
                    Text(if (isArabicUI) "إلغاء" else "Cancel", color = Color.Gray)
                }
            },
            containerColor = ReaderDarkBg,
            textContentColor = ReaderDarkText
        )
    }

    // Table of Contents Sheet
    if (showTocSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTocSheet = false },
            containerColor = ReaderDarkBg,
            contentColor = ReaderDarkText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (isArabicUI) "فهرس القصائد والأبواب" else "Table of Contents",
                    fontFamily = KhiterSerif,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val chapters = if (isPdfMode) {
                    listOf(
                        "Page 1: Title & Illuminated Cover" to 1,
                        "Page 2: Introduction & AI Synthesis" to 2,
                        "Page 3: Chapter I - Selected Excerpts & Verses" to 3,
                        "Page 4: Chapter II - Scholarly Commentary & Notes" to 4
                    )
                } else {
                    listOf(
                        "Ode 1: Stop, let us weep (Imru' al-Qais)" to 1,
                        "Ode 2: Tarafa ibn al-Abd's Remorse" to 42,
                        "Ode 3: Zuhayr ibn Abi Sulma - Peace & War" to 88,
                        "Ode 4: Labid ibn Rabi'ah's Desert Steed" to 134,
                        "Ode 5: Antarah ibn Shaddad's Chivalry" to 180,
                        "Ode 6: Amr ibn Kulthum's Defiance" to 226,
                        "Ode 7: Al-Harith ibn Hilliza's Counsel" to 270
                    )
                }

                chapters.forEach { (title, pageNum) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currentPage = pageNum
                                onProgressChange(pageNum, totalPages)
                                showTocSheet = false
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            fontSize = 14.sp,
                            color = if (currentPage == pageNum) KhiterGold else Color.White,
                            fontWeight = if (currentPage == pageNum) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text = "p. $pageNum",
                            fontSize = 12.sp,
                            color = ReaderDarkSecondary
                        )
                    }
                }
            }
        }
    }

    // Interactive Dictionary & Translation Dialog (X-Ray)
    showDictionaryDialog?.let { term ->
        AlertDialog(
            onDismissRequest = { showDictionaryDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Translate, contentDescription = null, tint = KhiterGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Khiter Lexicon & X-Ray: \"$term\"", fontFamily = KhiterSerif, color = KhiterGold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Classical Arabic Etymology:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterGoldDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "الدَّخُول: موضع مشهور في نجد بين رمال يبرين واليمامة، كان من منازل قبيلة امرئ القيس وأحبائه.",
                        fontSize = 14.sp,
                        color = Color.White,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Translation & Context:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterGoldDark
                    )
                    Text(
                        text = "Dakhool: A historic geographical basin in the central Arabian peninsula immortalized in pre-Islamic poetry.",
                        fontSize = 13.sp,
                        color = ReaderDarkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDictionaryDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)
                ) {
                    Text(if (isArabicUI) "تم" else "Got it")
                }
            },
            containerColor = ReaderDarkBg,
            textContentColor = ReaderDarkText
        )
    }
    if (showSimultaneousAudioBar || audiobookState.isPlaying) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (isPdfMode) 68.dp else 16.dp, start = 12.dp, end = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFA131A2E))
                .border(1.5.dp, KhiterGold, RoundedCornerShape(16.dp))
                .padding(12.dp)
                .testTag("simultaneous_audio_player_bar")
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = KhiterGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabicUI) "قراءة واستماع مباشر 🎧" else "Live Reading & Listening 🎧",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = KhiterGoldLight
                            )
                            Text(
                                text = if (book.audioUrl.isNotBlank()) book.audioUrl.substringAfterLast("/") else (if (isArabicUI) "المقطع الصوتي / بث M3U8 المرفق" else "Attached Audio Track"),
                                fontSize = 10.sp,
                                color = ReaderDarkSecondary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onSeek(-10) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Replay10,
                                contentDescription = "-10s",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(KhiterGold)
                                .clickable { onTogglePlay() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (audiobookState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(onClick = { onSeek(10) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Forward10,
                                contentDescription = "+10s",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        TextButton(
                            onClick = {
                                val nextSpeed = when (audiobookState.playbackSpeed) {
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    1.5f -> 2.0f
                                    else -> 1.0f
                                }
                                onSpeedChange(nextSpeed)
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            modifier = Modifier.width(36.dp)
                        ) {
                            Text(
                                text = "${audiobookState.playbackSpeed}x",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = KhiterGold
                            )
                        }

                        IconButton(onClick = { showSimultaneousAudioBar = false }, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Player",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                val currentPos = audiobookState.currentPositionSeconds
                val totalDur = if (audiobookState.totalDurationSeconds > 0) audiobookState.totalDurationSeconds else 3600
                val progress = (currentPos.toFloat() / totalDur.toFloat()).coerceIn(0f, 1f)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = String.format("%02d:%02d", currentPos / 60, currentPos % 60),
                        fontSize = 9.sp,
                        color = Color.LightGray
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = KhiterGold,
                        trackColor = Color(0xFF263252)
                    )
                    Text(
                        text = String.format("%02d:%02d", totalDur / 60, totalDur % 60),
                        fontSize = 9.sp,
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}
}

@Composable
private fun ThemeOptionButton(
    title: String,
    bg: Color,
    textColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(
                2.dp,
                if (isSelected) KhiterGold else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
