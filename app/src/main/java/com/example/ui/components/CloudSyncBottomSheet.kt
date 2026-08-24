package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.util.SyncTransferManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudSyncBottomSheet(
    allBooks: List<Book>,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onForceSync: suspend () -> Int,
    onImportBooks: suspend (List<Book>) -> Int
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncResultMsg by remember { mutableStateOf<String?>(null) }
    var syncCodeInput by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }

    val userUploadedBooks = remember(allBooks) {
        allBooks.filter {
            it.id.startsWith("local_") || it.id.startsWith("user_upload_") ||
            it.id.startsWith("admin_upload_") || it.subCategory.contains("المرفوعة") ||
            it.subCategory.contains("Uploaded") || it.publisher.contains("مكتبة الهاتف") ||
            it.publisher.contains("Personal Library") || it.publisher.contains("القراء") ||
            it.category.contains("Community")
        }
    }

    val generatedSyncCode = remember(userUploadedBooks) {
        if (userUploadedBooks.isNotEmpty()) {
            SyncTransferManager.exportBooksToSyncCode(userUploadedBooks)
        } else {
            ""
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KhiterDarkSurface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(KhiterGold.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = KhiterGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isArabic) "مزامنة ونقل الكتب السحابية 📲" else "Cloud & Multi-Device Sync 📲",
                            fontFamily = KhiterSerif,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterTextPrimary
                        )
                        Text(
                            text = if (isArabic) "مزامنة فورية بين جميع هواتفك وأجهزتك" else "Instant bidirectional sync across your devices",
                            fontSize = 11.sp,
                            color = KhiterTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tab selector (Cloud Sync vs Direct Code Transfer)
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = KhiterDarkSurfaceElevated,
                contentColor = KhiterGold,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = KhiterGold
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Text(
                            text = if (isArabic) "🔄 مزامنة سحابية" else "🔄 Cloud Sync",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTabIndex == 0) KhiterGold else KhiterTextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Text(
                            text = if (isArabic) "📥 استيراد من هاتف آخر" else "📥 Import Code",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTabIndex == 1) KhiterGold else KhiterTextSecondary
                        )
                    }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = {
                        Text(
                            text = if (isArabic) "📤 تصدير كتبي (${userUploadedBooks.size})" else "📤 Export (${userUploadedBooks.size})",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabIndex == 2) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTabIndex == 2) KhiterGold else KhiterTextSecondary
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            when (selectedTabIndex) {
                // Tab 0: Direct Cloud Sync
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF192238), Color(0xFF101726))))
                            .border(1.dp, KhiterGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(KhiterEmerald)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "خادم المزامنة السحابية: متصل نشط" else "Cloud Server: Active & Online",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KhiterEmerald
                                    )
                                }

                                Text(
                                    text = if (isArabic) "${userUploadedBooks.size} كتب مرفوعة" else "${userUploadedBooks.size} Uploaded",
                                    fontSize = 11.sp,
                                    color = KhiterGoldLight
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = if (isArabic)
                                    "اضغط على الزر أدناه لتنزيل الكتب التي رفعتها من هاتفك الآخر ورفع كتب هذا الهاتف تلقائياً."
                                else
                                    "Tap below to instantly download all books uploaded from your other phones and push local books to cloud.",
                                fontSize = 12.sp,
                                color = KhiterTextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    scope.launch {
                                        isSyncing = true
                                        syncResultMsg = null
                                        try {
                                            val newCount = onForceSync()
                                            syncResultMsg = if (isArabic) {
                                                if (newCount > 0) "✅ تم جلب $newCount كتاب جديد بنجاح وتحديث مكتبتك!" else "✅ السحابة محدثة بالكامل! جميع كتبك متطابقة."
                                            } else {
                                                if (newCount > 0) "✅ Fetched $newCount new books from other devices!" else "✅ Cloud is up to date! All devices synchronized."
                                            }
                                        } catch (e: Exception) {
                                            syncResultMsg = if (isArabic) "⚠️ حدث خطأ أثناء الاتصال بالسحابة" else "⚠️ Connection error occurred"
                                        } finally {
                                            isSyncing = false
                                        }
                                    }
                                },
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KhiterGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("force_cloud_sync_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.Black,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "جارٍ فحص ومزامنة السحابة..." else "Syncing with Cloud...",
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "مزامنة سحابية الآن (تحديث كل الهواتف) 🔄" else "Sync Cloud Now 🔄",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (syncResultMsg != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(KhiterEmerald.copy(alpha = 0.15f))
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = syncResultMsg ?: "",
                                        color = KhiterEmerald,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Tab 1: Direct Code Import from other phone
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(KhiterDarkCard)
                            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (isArabic) "استيراد كتب من هاتف آخر 📥" else "Import Books from Another Phone 📥",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterGoldLight
                        )
                        Text(
                            text = if (isArabic) "قم بلصق كود المزامنة السريع المنسوخ من هاتفك الآخر لتنزيل جميع كتبك فوراً بدون أي انتظار." else "Paste the sync code exported from your other phone to instantly load all books.",
                            fontSize = 11.5.sp,
                            color = KhiterTextSecondary,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = syncCodeInput,
                            onValueChange = { syncCodeInput = it },
                            placeholder = {
                                Text(
                                    text = if (isArabic) "الصق كود المزامنة هنا (يبدأ بـ KHITER_SYNC_)..." else "Paste sync code here (starts with KHITER_SYNC_)...",
                                    fontSize = 11.sp,
                                    color = KhiterTextMuted
                                )
                            },
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KhiterGold,
                                unfocusedBorderColor = KhiterDarkBorder,
                                focusedTextColor = KhiterTextPrimary,
                                unfocusedTextColor = KhiterTextPrimary,
                                focusedContainerColor = KhiterDarkSurfaceElevated,
                                unfocusedContainerColor = KhiterDarkSurfaceElevated
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("import_sync_code_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val item = clipboard.primaryClip?.getItemAt(0)
                                    if (item != null && !item.text.isNullOrBlank()) {
                                        syncCodeInput = item.text.toString()
                                        Toast.makeText(context, if (isArabic) "تم لصق الكود من الحافظة" else "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, if (isArabic) "الحافظة فارغة" else "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KhiterDarkSurfaceElevated,
                                    contentColor = KhiterGold
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = if (isArabic) "📋 لصق من الحافظة" else "📋 Paste", fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    if (syncCodeInput.isBlank()) {
                                        Toast.makeText(context, if (isArabic) "يرجى إدخال كود المزامنة أولاً" else "Please enter sync code first", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    scope.launch {
                                        isImporting = true
                                        try {
                                            val importedBooks = SyncTransferManager.importBooksFromSyncCode(syncCodeInput)
                                            if (importedBooks.isNotEmpty()) {
                                                val count = onImportBooks(importedBooks)
                                                Toast.makeText(
                                                    context,
                                                    if (isArabic) "🎉 تم استيراد $count كتاب بنجاح وإضافتها لمكتبتك!" else "🎉 Imported $count books successfully!",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                syncCodeInput = ""
                                                onDismiss()
                                            } else {
                                                Toast.makeText(context, if (isArabic) "⚠️ كود المزامنة غير صالح أو تالف" else "⚠️ Invalid sync code", Toast.LENGTH_LONG).show()
                                            }
                                        } finally {
                                            isImporting = false
                                        }
                                    }
                                },
                                enabled = !isImporting && syncCodeInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KhiterGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.2f).testTag("confirm_import_button")
                            ) {
                                if (isImporting) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                                } else {
                                    Text(text = if (isArabic) "استيراد الكتب الآن 📥" else "Import Now 📥", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Tab 2: Export Sync Code to share with other phone
                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(KhiterDarkCard)
                            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (isArabic) "تصدير كود المزامنة إلى هاتف آخر 📤" else "Export Sync Code to Another Phone 📤",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KhiterGoldLight
                        )
                        Text(
                            text = if (isArabic)
                                "انسخ هذا الكود وأرسله عبر الواتساب أو الصقه في هاتفك الآخر لتنزيل جميع كتبك المرفوعة ($userUploadedBooks.size) فوراً!"
                            else
                                "Copy this token to import your ${userUploadedBooks.size} uploaded books on another device immediately.",
                            fontSize = 11.5.sp,
                            color = KhiterTextSecondary,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        if (userUploadedBooks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) "لم تقم برفع أي كتب في هذا الهاتف بعد. ارفع كتاباً أولاً من الصفحة الرئيسية لتوليد كود المزامنة." else "No local books uploaded on this device yet.",
                                    color = KhiterTextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(KhiterDarkSurfaceElevated)
                                    .border(1.dp, KhiterGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = generatedSyncCode,
                                    color = KhiterGoldLight,
                                    fontSize = 10.sp,
                                    maxLines = 3
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Khiter Sync Code", generatedSyncCode)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(
                                        context,
                                        if (isArabic) "✅ تم نسخ كود المزامنة! الصقه في هاتفك الآخر الآن" else "✅ Copied sync code! Paste it on your other phone",
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KhiterGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("copy_sync_code_button")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) "نسخ كود المزامنة إلى الحافظة 📋" else "Copy Sync Code to Clipboard 📋",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
