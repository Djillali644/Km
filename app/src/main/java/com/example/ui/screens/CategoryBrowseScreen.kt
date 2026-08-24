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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Book
import com.example.ui.components.BookCoverCard
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary

@Composable
fun CategoryBrowseScreen(
    category: String,
    books: List<Book>,
    onBack: () -> Unit,
    onBookClick: (Book) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedLanguageFilter by remember { mutableStateOf("All") }
    var selectedFormatFilter by remember { mutableStateOf("All") }

    val filteredBooks = books.filter { book ->
        val matchesCategory = if (category == "All Categories") true else book.category.contains(category, ignoreCase = true) || category.contains(book.category, ignoreCase = true)
        val matchesLanguage = if (selectedLanguageFilter == "All") true else book.language == selectedLanguageFilter.lowercase()
        val matchesFormat = if (selectedFormatFilter == "All") true else book.format == selectedFormatFilter
        matchesCategory && matchesLanguage && matchesFormat
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Navigation Bar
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
                        text = category,
                        fontFamily = KhiterSerif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterTextPrimary
                    )
                    Text(
                        text = "${filteredBooks.size} ${if (isArabic) "عناوين متاحة" else "titles available"}",
                        fontSize = 11.sp,
                        color = KhiterGold
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = "Filter",
                tint = KhiterGold,
                modifier = Modifier.size(22.dp)
            )
        }

        // Filter Pills Row (Language: All, AR, EN | Format: EPUB, PDF, AUDIO)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "AR", "EN").forEach { lang ->
                val isSelected = selectedLanguageFilter == lang
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) KhiterGold else KhiterDarkCard)
                        .border(1.dp, if (isSelected) KhiterGold else KhiterDarkBorder, RoundedCornerShape(16.dp))
                        .clickable { selectedLanguageFilter = lang }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (lang == "All") (if (isArabic) "جميع اللغات" else "All Languages") else lang,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.Black else KhiterTextPrimary
                    )
                }
            }

            listOf("EPUB", "PDF", "AUDIOBOOK").forEach { fmt ->
                val isSelected = selectedFormatFilter == fmt
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) KhiterGold else KhiterDarkCard)
                        .border(1.dp, if (isSelected) KhiterGold else KhiterDarkBorder, RoundedCornerShape(16.dp))
                        .clickable { selectedFormatFilter = if (isSelected) "All" else fmt }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = fmt,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.Black else KhiterTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Grid of Books
        if (filteredBooks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isArabic) "لا توجد كتب مطابقة للتصنيف المختار حالياً" else "No titles match this filter.",
                    color = KhiterTextSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 130.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredBooks) { book ->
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
