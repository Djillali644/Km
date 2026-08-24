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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterDarkSurfaceElevated
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary

@Composable
fun ProfileScreen(
    profile: UserProfile,
    isArabic: Boolean,
    onToggleLanguage: () -> Unit,
    onSelectLanguageArabic: (Boolean) -> Unit,
    onOpenAdmin: () -> Unit,
    onSwitchProfile: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var selectedCurrency by remember { mutableStateOf("USD ($)") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Avatar & Name Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(KhiterDarkCard, Color(0xFF161E30))
                        )
                    )
                    .border(1.dp, KhiterGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF13192B))
                        .border(2.dp, KhiterGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        fontFamily = KhiterSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = KhiterGoldLight
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        fontFamily = KhiterSerif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterTextPrimary
                    )
                    Text(
                        text = profile.email,
                        fontSize = 12.sp,
                        color = KhiterTextSecondary
                    )

                    Row(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(KhiterGold)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "KHITER PLUS VIP",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        // Profile Switcher (Personal / Kids Mode)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KhiterDarkCard)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = if (isArabic) "تبديل الملف الشخصي" else "Switch Profile",
                    fontFamily = KhiterSerif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    profile.availableProfiles.forEach { prof ->
                        val isSelected = profile.currentProfile == prof
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) KhiterDarkSurfaceElevated else KhiterDarkBackground)
                                .border(1.dp, if (isSelected) KhiterGold else KhiterDarkBorder, RoundedCornerShape(10.dp))
                                .clickable { onSwitchProfile(prof) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = prof,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) KhiterGold else KhiterTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // App Settings Group
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KhiterDarkCard)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
            ) {
                ProfileOptionRow(
                    icon = Icons.Default.Language,
                    title = if (isArabic) "اللغة / Language" else "Language / اللغة",
                    value = if (isArabic) "العربية (RTL)" else "English (LTR)",
                    onClick = { showLanguageDialog = true }
                )

                HorizontalDivider(color = KhiterDarkBorder)

                ProfileOptionRow(
                    icon = Icons.Default.Payments,
                    title = if (isArabic) "العملة الإقليمية" else "Regional Currency",
                    value = selectedCurrency,
                    onClick = { showCurrencyDialog = true }
                )

                HorizontalDivider(color = KhiterDarkBorder)

                ProfileOptionRow(
                    icon = Icons.Default.AdminPanelSettings,
                    title = if (isArabic) "لوحة إدارة المكتبة (Enterprise)" else "Enterprise Admin Panel",
                    value = "Open Ingest",
                    onClick = onOpenAdmin
                )

                HorizontalDivider(color = KhiterDarkBorder)

                ProfileOptionRow(
                    icon = Icons.Default.DarkMode,
                    title = if (isArabic) "المظهر والتخصيص" else "App Theme",
                    value = "Khiter Dark Gold",
                    onClick = { /* Theme selector */ }
                )
            }
        }

        // About & Version Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KhiterDarkCard)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "KHITER STORE v2.4.0",
                    fontFamily = KhiterSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = KhiterGold
                )
                Text(
                    text = "Universal Digital Library System • Global Edition",
                    fontSize = 11.sp,
                    color = KhiterTextMuted,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26191B), contentColor = Color(0xFFFF5252))
                ) {
                    Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isArabic) "تسجيل الخروج" else "Sign Out", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Language Selector Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(if (isArabic) "اختر لغة التطبيق" else "Select App Language", fontFamily = KhiterSerif, color = KhiterGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectLanguageArabic(false)
                                showLanguageDialog = false
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("English (LTR)", color = if (!isArabic) KhiterGold else Color.White, fontWeight = if (!isArabic) FontWeight.Bold else FontWeight.Normal)
                        if (!isArabic) Icon(Icons.Default.Check, contentDescription = null, tint = KhiterGold)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectLanguageArabic(true)
                                showLanguageDialog = false
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("العربية (RTL - واجهة كاملة)", color = if (isArabic) KhiterGold else Color.White, fontWeight = if (isArabic) FontWeight.Bold else FontWeight.Normal)
                        if (isArabic) Icon(Icons.Default.Check, contentDescription = null, tint = KhiterGold)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectLanguageArabic(false)
                                showLanguageDialog = false
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Français (French)", color = Color.White)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showLanguageDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)) {
                    Text(if (isArabic) "تم" else "Done")
                }
            },
            containerColor = KhiterDarkCard,
            textContentColor = KhiterTextPrimary
        )
    }

    // Currency Selector Dialog
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = { Text(if (isArabic) "اختر العملة" else "Select Currency", fontFamily = KhiterSerif, color = KhiterGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("USD ($)", "EUR (€)", "SAR (﷼)", "AED (د.إ)", "GBP (£)").forEach { curr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCurrency = curr
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(curr, color = if (selectedCurrency == curr) KhiterGold else Color.White, fontWeight = if (selectedCurrency == curr) FontWeight.Bold else FontWeight.Normal)
                            if (selectedCurrency == curr) Icon(Icons.Default.Check, contentDescription = null, tint = KhiterGold)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showCurrencyDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = KhiterGold, contentColor = Color.Black)) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            },
            containerColor = KhiterDarkCard,
            textContentColor = KhiterTextPrimary
        )
    }
}

@Composable
private fun ProfileOptionRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = KhiterGold, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, fontSize = 14.sp, color = KhiterTextPrimary, fontWeight = FontWeight.Medium)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, fontSize = 12.sp, color = KhiterTextSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = KhiterTextMuted, modifier = Modifier.size(14.dp))
        }
    }
}
