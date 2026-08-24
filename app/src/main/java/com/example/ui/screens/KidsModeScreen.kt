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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Book
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterSerif

@Composable
fun KidsModeScreen(
    onExitKidsMode: () -> Unit,
    onBookClick: (Book) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val kidsBooks = listOf(
        Book(
            id = "kids_1",
            title = "The Little Star's Journey",
            titleArabic = "رحلة النجمة الصغيرة",
            author = "Sarah Jenkins",
            coverUrl = "https://images.unsplash.com/photo-1512820790803-83ca734da794?q=80&w=400&auto=format&fit=crop",
            category = "Children's Books",
            description = "A delightful illustrated tale about courage and kindness.",
            rating = 5.0,
            pageCount = 32,
            language = "ar",
            contentSample = "Once upon a time in the quiet night sky, a tiny golden star named Noor wanted to explore the Earth."
        ),
        Book(
            id = "kids_2",
            title = "Tales of Sinbad & The Flying Carpet",
            titleArabic = "مغامرات السندباد والبساط الطائر",
            author = "Classic Folktales",
            coverUrl = "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?q=80&w=400&auto=format&fit=crop",
            category = "Children's Books",
            description = "Exciting adventurous tales with vibrant illustrations.",
            rating = 4.9,
            pageCount = 48,
            language = "ar",
            contentSample = "Sinbad looked out at the boundless ocean, ready for his greatest voyage yet."
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1B2E3C), Color(0xFF0F1A24))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        // Top Kids Banner & Exit Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB74D)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.ChildCare, contentDescription = null, tint = Color.Black)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isArabic) "عالم الأطفال الصغار" else "Khiter Kids Mode",
                        fontFamily = KhiterSerif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isArabic) "محتوى آمن ومصوّر 100%" else "Curated, Safe & Illustrated",
                        fontSize = 11.sp,
                        color = Color(0xFFFFB74D)
                    )
                }
            }

            Button(
                onClick = onExitKidsMode,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3D4D), contentColor = Color.White)
            ) {
                Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isArabic) "خروج الأهل" else "Parent Exit", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Timer badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF263747))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = Color(0xFFFFB74D))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isArabic) "مؤقت القراءة اليومي: متبقي 25 دقيقة" else "Daily Reading Limit: 25 mins remaining",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(kidsBooks) { book ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF263747))
                        .clickable { onBookClick(book) }
                        .padding(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        AsyncImage(
                            model = book.coverUrl,
                            contentDescription = book.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                        fontFamily = KhiterSerif,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )

                    Text(
                        text = "${book.pageCount} ${if (isArabic) "صفحة مصورة" else "illustrated pages"}",
                        fontSize = 10.sp,
                        color = Color(0xFFFFB74D)
                    )
                }
            }
        }
    }
}
