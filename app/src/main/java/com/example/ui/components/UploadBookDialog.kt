package com.example.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Star
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Book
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
import com.example.util.PdfManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UploadBookBottomSheet(
    onDismiss: () -> Unit,
    onBookUploaded: (Book) -> Unit,
    isArabic: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bookTitle by remember { mutableStateOf("") }
    var bookAuthor by remember { mutableStateOf("") }
    var bookCategoryCustom by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(if (isArabic) "الأدب العربي" else "Arabic Classical Literature") }
    var bookPageCountText by remember { mutableStateOf("") }
    var bookDescriptionText by remember { mutableStateOf("") }
    var bookRating by remember { mutableStateOf(5.0) }
    var coverImageUri by remember { mutableStateOf<Uri?>(null) }
    var pdfFileUri by remember { mutableStateOf<Uri?>(null) }
    var pdfFileName by remember { mutableStateOf("") }
    var audioFileUri by remember { mutableStateOf<Uri?>(null) }
    var audioFileName by remember { mutableStateOf("") }
    var m3u8UrlInput by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val categories = if (isArabic) {
        listOf("الأدب العربي", "الشعر والتراث", "الفلسفة والحكمة", "العلوم والتاريخ", "روايات وقصص", "التنمية الذاتية", "دراسات إسلامية")
    } else {
        listOf("Arabic Classical Literature", "Philosophy", "Science & Technology", "Poetry & Arts", "History & Heritage", "Fiction", "Personal Growth")
    }

    // Image Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        coverImageUri = uri
    }

    // PDF File Picker Launcher
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            pdfFileUri = uri
            val extractedName = PdfManager.getFileNameFromUri(context, uri)
            pdfFileName = extractedName
            // If title is blank, use file name without extension
            if (bookTitle.isBlank()) {
                bookTitle = extractedName.substringBeforeLast(".")
            }
        }
    }

    // Audio / M3U8 File Picker Launcher
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            audioFileUri = uri
            val extractedName = PdfManager.getFileNameFromUri(context, uri)
            audioFileName = extractedName
            if (bookTitle.isBlank()) {
                bookTitle = extractedName.substringBeforeLast(".")
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = KhiterDarkSurface,
        contentColor = KhiterTextPrimary,
        modifier = modifier.testTag("upload_book_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(KhiterGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            tint = KhiterGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "رفع كتاب جديد من الهاتف" else "Upload Book from Phone",
                            fontFamily = KhiterSerif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterGold
                        )
                        Text(
                            text = if (isArabic) "إضافة الغلاف، العنوان، المؤلف، وملف PDF" else "Add cover image, title, author & PDF file",
                            fontSize = 11.sp,
                            color = KhiterTextSecondary
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = KhiterTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Cover Image Upload Box
            Text(
                text = if (isArabic) "1. صورة غلاف الكتاب" else "1. Book Cover Image",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGoldLight
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(KhiterDarkCard)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                    .clickable { imagePickerLauncher.launch("image/*") }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cover preview or placeholder
                Box(
                    modifier = Modifier
                        .size(width = 65.dp, height = 90.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KhiterDarkSurfaceElevated)
                        .border(1.dp, if (coverImageUri != null) KhiterGold else KhiterDarkBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverImageUri != null) {
                        AsyncImage(
                            model = coverImageUri,
                            contentDescription = "Selected Cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Pick Cover",
                            tint = KhiterGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (coverImageUri != null) {
                            if (isArabic) "تم تحديد صورة الغلاف ✓" else "Cover Image Selected ✓"
                        } else {
                            if (isArabic) "انقر لاختيار صورة الغلاف من المعرض" else "Tap to choose cover from gallery"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (coverImageUri != null) KhiterEmerald else KhiterTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) "يدعم ملفات JPG و PNG عالية الدقة" else "Supports high-res JPG & PNG files",
                        fontSize = 11.sp,
                        color = KhiterTextSecondary
                    )
                }

                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KhiterGold.copy(alpha = 0.2f),
                        contentColor = KhiterGold
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (isArabic) "تصفح" else "Browse", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Book Title & Author Inputs
            Text(
                text = if (isArabic) "2. معلومات الكتاب" else "2. Book Details",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGoldLight
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = bookTitle,
                onValueChange = { bookTitle = it },
                label = { Text(if (isArabic) "عنوان / اسم الكتاب *" else "Book Title *") },
                leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, tint = KhiterGold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_book_title_input"),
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

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = bookAuthor,
                onValueChange = { bookAuthor = it },
                label = { Text(if (isArabic) "اسم الكاتب / المؤلف *" else "Author Name *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = KhiterGold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_book_author_input"),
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

            Spacer(modifier = Modifier.height(10.dp))

            // Page Count Input
            OutlinedTextField(
                value = bookPageCountText,
                onValueChange = { if (it.all { char -> char.isDigit() }) bookPageCountText = it },
                label = { Text(if (isArabic) "عدد صفحات الكتاب (مثال: 240)" else "Page Count (e.g. 240)") },
                leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null, tint = KhiterGold) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_book_page_count_input"),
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

            Spacer(modifier = Modifier.height(10.dp))

            // Book Description Input
            OutlinedTextField(
                value = bookDescriptionText,
                onValueChange = { bookDescriptionText = it },
                label = { Text(if (isArabic) "وصف وتلخيص الكتاب (كتابياً) *" else "Book Description / Summary *") },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = KhiterGold) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("upload_book_description_input"),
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

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Star Rating Selector
            Text(
                text = if (isArabic) "تقييم الكتاب (اختر عدد النجوم):" else "Book Rating (Select Stars):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGoldLight
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(KhiterDarkCard)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { star ->
                        val isFilled = star <= bookRating.toInt()
                        Icon(
                            imageVector = if (isFilled) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = "$star Stars",
                            tint = if (isFilled) KhiterGold else KhiterTextMuted,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { bookRating = star.toDouble() }
                        )
                    }
                }

                Text(
                    text = "${bookRating.toInt()} / 5 (${
                        when (bookRating.toInt()) {
                            5 -> if (isArabic) "ممتاز جداً ⭐" else "Excellent ⭐"
                            4 -> if (isArabic) "جيد جداً ⭐" else "Very Good ⭐"
                            3 -> if (isArabic) "جيد ⭐" else "Good ⭐"
                            2 -> if (isArabic) "مقبول ⭐" else "Fair ⭐"
                            else -> if (isArabic) "ضعيف ⭐" else "Poor ⭐"
                        }
                    })",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. PDF File Selector
            Text(
                text = if (isArabic) "3. ملف PDF الخاص بالكتاب *" else "3. Book PDF Document *",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGoldLight
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (pdfFileUri != null) Color(0xFF1E2845) else KhiterDarkCard)
                    .border(
                        1.5.dp,
                        if (pdfFileUri != null) KhiterGold else KhiterDarkBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { pdfPickerLauncher.launch("application/pdf") }
                    .padding(16.dp)
            ) {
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
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (pdfFileUri != null) Color(0xFFBA1A1A) else KhiterDarkSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            if (pdfFileUri != null) {
                                Text(
                                    text = pdfFileName.ifBlank { "book_document.pdf" },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterGoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) "ملف PDF جاهز للقراءة والتصفح ✓" else "PDF Ready for reading ✓",
                                    fontSize = 11.sp,
                                    color = KhiterEmerald
                                )
                            } else {
                                Text(
                                    text = if (isArabic) "اختر ملف PDF من الهاتف" else "Select PDF from Phone",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterTextPrimary
                                )
                                Text(
                                    text = if (isArabic) "انقر هنا لتحديد ملف الكتاب من ملفاتك" else "Tap here to browse device storage",
                                    fontSize = 11.sp,
                                    color = KhiterTextSecondary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { pdfPickerLauncher.launch("application/pdf") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pdfFileUri != null) KhiterEmerald else KhiterGold,
                            contentColor = if (pdfFileUri != null) Color.White else Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (pdfFileUri != null) (if (isArabic) "تغيير" else "Change") else (if (isArabic) "اختيار PDF" else "Pick PDF"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Audio File / M3U8 Stream Selector
            Text(
                text = if (isArabic) "4. الملف الصوتي / بث M3U8 (اختياري)" else "4. Audio File / M3U8 Stream (Optional)",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGoldLight
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (audioFileUri != null || m3u8UrlInput.isNotBlank()) Color(0xFF1E2845) else KhiterDarkCard)
                    .border(
                        1.5.dp,
                        if (audioFileUri != null || m3u8UrlInput.isNotBlank()) KhiterGold else KhiterDarkBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { audioPickerLauncher.launch("*/*") }
                    .padding(16.dp)
            ) {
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
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (audioFileUri != null || m3u8UrlInput.isNotBlank()) KhiterGold.copy(alpha = 0.2f) else KhiterDarkSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "Audio/M3U8",
                                tint = KhiterGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            if (audioFileUri != null) {
                                Text(
                                    text = audioFileName.ifBlank { "audio_track.m3u8" },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KhiterGoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) "ملف صوتي / M3U8 جاهز للاستماع ✓" else "Audio / M3U8 File Attached ✓",
                                    fontSize = 11.sp,
                                    color = KhiterEmerald
                                )
                            } else {
                                Text(
                                    text = if (isArabic) "اختر ملف صوتي أو m3u8 من الهاتف" else "Select Audio or .m3u8 file from Phone",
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
                        onClick = { audioPickerLauncher.launch("*/*") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (audioFileUri != null) KhiterEmerald else KhiterGold.copy(alpha = 0.2f),
                            contentColor = if (audioFileUri != null) Color.White else KhiterGold
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (audioFileUri != null) (if (isArabic) "تغيير" else "Change") else (if (isArabic) "اختر ملف" else "Pick File"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = m3u8UrlInput,
                onValueChange = { m3u8UrlInput = it },
                label = { Text(if (isArabic) "أو ألصق رابط بث M3U8 مباشر (URL)" else "Or Paste M3U8 Stream URL") },
                placeholder = { Text("https://example.com/stream.m3u8") },
                leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, tint = KhiterGold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_book_m3u8_input"),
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

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Category Selector
            Text(
                text = if (isArabic) "5. نوع وتصنيف الكتاب (كتابةً أو اختياراً)" else "5. Book Genre & Category",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGoldLight
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = bookCategoryCustom,
                onValueChange = { bookCategoryCustom = it },
                label = { Text(if (isArabic) "اكتب نوع / تصنيف الكتاب هنا *" else "Type Book Genre / Category *") },
                placeholder = { Text(if (isArabic) "مثال: رواية تاريخية، شعر وتراث، تنمية ذاتية..." else "e.g. Historical Novel, Poetry, Tech...") },
                leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = KhiterGold) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("upload_book_category_input"),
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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isArabic) "أو اختر تصنيفاً سريعاً من الأقسام التالية:" else "Or select a quick category below:",
                fontSize = 11.sp,
                color = KhiterTextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { cat ->
                    val isSelected = bookCategoryCustom == cat || (bookCategoryCustom.isBlank() && selectedCategory == cat)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) KhiterGold else KhiterDarkCard)
                            .border(1.dp, if (isSelected) KhiterGold else KhiterDarkBorder, RoundedCornerShape(16.dp))
                            .clickable {
                                selectedCategory = cat
                                bookCategoryCustom = cat
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.Black else KhiterTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = {
                    if (bookTitle.isBlank()) {
                        Toast.makeText(context, if (isArabic) "يرجى كتابة عنوان الكتاب" else "Please enter book title", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val authorName = bookAuthor.ifBlank { if (isArabic) "مؤلف محلي" else "Local Author" }
                    val bookId = "local_upload_${System.currentTimeMillis()}"

                    isSaving = true
                    scope.launch {
                        // 1. Copy PDF to internal storage if provided
                        var finalPdfFile = pdfFileUri?.let { uri ->
                            PdfManager.savePdfFromUri(context, bookId, uri)
                        }

                        // 2. Save Audio File / M3U8 Stream if provided
                        var finalAudioPath = m3u8UrlInput.trim()
                        audioFileUri?.let { uri ->
                            val audioFile = PdfManager.saveAudioFileFromUri(context, bookId, uri, audioFileName)
                            if (audioFile != null) {
                                finalAudioPath = audioFile.absolutePath
                            }
                        }

                        // Determine page count
                        val parsedPageCount = bookPageCountText.toIntOrNull() ?: if (finalPdfFile != null) {
                            PdfManager.getPdfPageCount(finalPdfFile)
                        } else {
                            180
                        }

                        val finalCategory = bookCategoryCustom.ifBlank { selectedCategory }
                        val finalDescription = bookDescriptionText.ifBlank {
                            if (isArabic) "كتاب مرفوع من القراء متاح للقراءة والاستماع بملفات PDF والصوتيات."
                            else "Community uploaded book available for reading and listening."
                        }

                        var tempBook = Book(
                            id = bookId,
                            title = bookTitle,
                            titleArabic = if (isArabic) bookTitle else "",
                            author = authorName,
                            authorArabic = if (isArabic) authorName else "",
                            coverUrl = "",
                            pdfUrl = finalPdfFile?.absolutePath ?: "",
                            category = finalCategory,
                            subCategory = if (isArabic) "كتب الهاتف المرفوعة" else "Uploaded Local Books",
                            description = finalDescription,
                            descriptionArabic = if (isArabic) finalDescription else "",
                            rating = bookRating,
                            reviewsCount = 1,
                            pageCount = parsedPageCount,
                            currentPage = 1,
                            percentRead = 1,
                            language = if (isArabic) "ar" else "en",
                            price = 0.0,
                            format = if (finalAudioPath.isNotBlank() && finalPdfFile == null) "AUDIOBOOK" else "PDF",
                            fileSizeMb = 12.0,
                            isDownloaded = true,
                            isFeatured = true,
                            isTrending = false,
                            audioDurationMinutes = if (finalAudioPath.isNotBlank()) 60 else 0,
                            audioUrl = finalAudioPath,
                            narrator = if (finalAudioPath.isNotBlank()) (if (isArabic) "تسجيل كتاب صوتی/M3U8" else "Local M3U8 Stream") else "",
                            publisher = if (isArabic) "مكتبة الهاتف وقراء التطبيق" else "Community Reader Library",
                            publishYear = 2026,
                            isbn = "LOCAL-PDF-${bookId.takeLast(6)}",
                            contentSample = finalDescription,
                            contentArabicSample = finalDescription,
                            aiSummary = finalDescription,
                            shelf = "reading"
                        )

                        // If user didn't select a PDF file, generate a sample PDF document for this book title & author so they can still read it as PDF!
                        if (finalPdfFile == null) {
                            finalPdfFile = PdfManager.createSamplePdfFile(context, tempBook)
                        }

                        // 3. Save or render Cover Image
                        var finalCoverPath = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
                        if (coverImageUri != null) {
                            val coverFile = PdfManager.saveCoverImageFromUri(context, bookId, coverImageUri!!)
                            if (coverFile != null) {
                                finalCoverPath = coverFile.absolutePath
                            }
                        } else if (finalPdfFile != null) {
                            val renderedCover = PdfManager.savePdfPageAsCover(context, bookId, finalPdfFile!!)
                            if (renderedCover != null) {
                                finalCoverPath = renderedCover.absolutePath
                            }
                        }

                        val newBook = tempBook.copy(
                            coverUrl = finalCoverPath,
                            pdfUrl = finalPdfFile?.absolutePath ?: tempBook.pdfUrl
                        )

                        isSaving = false
                        Toast.makeText(context, if (isArabic) "تمت إضافة الكتاب بنجاح إلى مكتبتك!" else "Book uploaded successfully!", Toast.LENGTH_SHORT).show()
                        onBookUploaded(newBook)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_upload_book_button"),
                enabled = !isSaving && bookTitle.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KhiterGold,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isArabic) "جارٍ حفظ وتجهيز الكتاب..." else "Saving Book...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "حفظ وإضافة الكتاب إلى مكتبتي" else "Save & Add to My Library",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
