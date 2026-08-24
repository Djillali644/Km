package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary
import com.example.ui.viewmodel.MainTab

@Composable
fun KhiterTopBar(
    isArabic: Boolean,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCrownClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSyncClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("top_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = KhiterTextPrimary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Brand Wordmark
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "KHITER",
                        fontFamily = KhiterSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = KhiterGold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "STORE",
                        fontFamily = KhiterSerif,
                        fontWeight = FontWeight.Light,
                        fontSize = 18.sp,
                        color = KhiterTextPrimary,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = if (isArabic) "عالم الكتب بين يديك" else "Premium Digital Library",
                    fontSize = 10.sp,
                    color = KhiterGoldDark,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Cloud Sync Icon Button
            IconButton(
                onClick = onSyncClick,
                modifier = Modifier.size(36.dp).testTag("top_cloud_sync_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Cloud Sync & Transfer",
                    tint = KhiterGold
                )
            }

            // Language pill toggle
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(KhiterDarkSurfaceElevated)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(16.dp))
                    .clickable { onToggleLanguage() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("language_toggle_pill"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isArabic) "AR ⇄ EN" else "EN ⇄ AR",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold
                )
            }

            IconButton(
                onClick = onCrownClick,
                modifier = Modifier.size(36.dp).testTag("crown_premium_button")
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Premium Plus",
                    tint = KhiterGold
                )
            }

            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.size(36.dp).testTag("notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        Badge(containerColor = KhiterGold, contentColor = Color.Black) {
                            Text("3", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = KhiterTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun KhiterSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onVoiceClick: () -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .testTag("main_search_input"),
        placeholder = {
            Text(
                text = placeholder,
                color = KhiterTextMuted,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = KhiterGold
            )
        },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear",
                            tint = KhiterTextMuted
                        )
                    }
                }
                IconButton(onClick = onVoiceClick) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice Search",
                        tint = KhiterTextSecondary
                    )
                }
                IconButton(onClick = onScanClick) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scan ISBN Barcode",
                        tint = KhiterGold
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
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

@Composable
fun KhiterBottomNavBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.navigationBarsPadding(),
        containerColor = KhiterDarkSurface,
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple(MainTab.HOME, Icons.Default.Home, if (isArabic) "الرئيسية" else "Home"),
            Triple(MainTab.DISCOVER, Icons.Default.Explore, if (isArabic) "استكشف" else "Discover"),
            Triple(MainTab.LIBRARY, Icons.Default.AutoStories, if (isArabic) "مكتبتي" else "Library"),
            Triple(MainTab.COMMUNITY, Icons.Default.Headphones, if (isArabic) "النوادي" else "Community"),
            Triple(MainTab.PROFILE, Icons.Default.Person, if (isArabic) "حسابي" else "Profile")
        )

        items.forEach { (tab, icon, label) ->
            val isSelected = selectedTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) KhiterGold else KhiterTextMuted
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) KhiterGold else KhiterTextMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = KhiterGold.copy(alpha = 0.15f),
                    selectedIconColor = KhiterGold,
                    unselectedIconColor = KhiterTextMuted
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

fun resolveBookCoverModel(coverUrl: String): Any {
    if (coverUrl.isBlank()) {
        return "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
    }
    if (coverUrl.startsWith("data:image/")) {
        try {
            val commaIndex = coverUrl.indexOf(",")
            if (commaIndex != -1) {
                val base64Str = coverUrl.substring(commaIndex + 1)
                val bytes = android.util.Base64.decode(base64Str, android.util.Base64.DEFAULT)
                if (bytes.isNotEmpty()) {
                    return bytes
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("BookCover", "Error decoding base64 cover", e)
        }
        return "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
    }
    if (coverUrl.startsWith("/")) {
        val file = java.io.File(coverUrl)
        if (file.exists()) {
            return file
        }
        return "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=600&auto=format&fit=crop"
    }
    return coverUrl
}

@Composable
fun BookCoverCard(
    book: Book,
    onClick: () -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier,
    showProgress: Boolean = false
) {
    Column(
        modifier = modifier
            .width(135.dp)
            .clickable { onClick() }
            .testTag("book_card_${book.id}")
    ) {
        Box(
            modifier = Modifier
                .width(135.dp)
                .height(195.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KhiterDarkCard)
                .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
        ) {
            AsyncImage(
                model = resolveBookCoverModel(book.coverUrl),
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (book.isPremium) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(KhiterGold)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PLUS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                } else if (book.price == 0.0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(KhiterGoldDark.copy(alpha = 0.9f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isArabic) "مجاني" else "FREE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                if (book.format.equals("PDF", ignoreCase = true)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFBA1A1A))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PDF",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            if (book.audioDurationMinutes > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = "Audiobook",
                        tint = KhiterGold,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        if (showProgress && book.percentRead > 0) {
            Spacer(modifier = Modifier.height(6.dp))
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
                text = "${book.percentRead}% ${if (isArabic) "مكتمل" else "read"}",
                fontSize = 10.sp,
                color = KhiterGold,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
            fontFamily = KhiterSerif,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rating",
                tint = KhiterGold,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "${book.rating}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterGold
            )
        }
    }
}
