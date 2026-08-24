package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReadingGoal
import com.example.ui.theme.KhiterAmber
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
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

@Composable
fun ReadingWrappedScreen(
    goal: ReadingGoal,
    onBack: () -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = KhiterTextPrimary
                    )
                }

                Text(
                    text = if (isArabic) "حصاد القراءة السنوي 2026" else "2026 Reading Wrapped",
                    fontFamily = KhiterSerif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold
                )

                IconButton(onClick = { /* Share */ }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = KhiterGoldLight
                    )
                }
            }
        }

        // Hero Wrapped Infographic Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2C220E),
                                Color(0xFF191307),
                                Color(0xFF0F1526)
                            )
                        )
                    )
                    .border(2.dp, KhiterGold, RoundedCornerShape(20.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(KhiterGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = KhiterGold, modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isArabic) "أنت ضمن أفضل 5% من القراء هذا العام!" else "You're in the Top 5% of Global Readers!",
                        fontFamily = KhiterSerif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 4-Card Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WrappedStatBox(
                            title = if (isArabic) "كتب مكتملة" else "Books Read",
                            value = "${goal.completedBooks}",
                            subtitle = "of ${goal.targetBooks} goal",
                            color = KhiterGold,
                            modifier = Modifier.weight(1f)
                        )
                        WrappedStatBox(
                            title = if (isArabic) "سلسلة متواصلة" else "Streak",
                            value = "${goal.currentStreakDays} Days",
                            subtitle = "Best: ${goal.longestStreakDays}d 🔥",
                            color = KhiterAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WrappedStatBox(
                            title = if (isArabic) "دقائق القراءة" else "Minutes Read",
                            value = "${goal.totalMinutesRead}",
                            subtitle = "80.3 Hours",
                            color = KhiterEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        WrappedStatBox(
                            title = if (isArabic) "نقاط الخبرة XP" else "Reader XP",
                            value = "${goal.xpPoints}",
                            subtitle = "Scholar Tier",
                            color = KhiterPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Annual Reading Goal Progress Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(KhiterDarkCard)
                    .border(1.dp, KhiterDarkBorder, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "تحدي قراءة 2026" else "2026 Reading Challenge",
                        fontFamily = KhiterSerif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterTextPrimary
                    )
                    Text(
                        text = "${goal.completedBooks}/${goal.targetBooks} Books",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = KhiterGold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { goal.completedBooks.toFloat() / goal.targetBooks },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = KhiterGold,
                    trackColor = KhiterDarkBorder
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isArabic) "أنت متقدم بـ 3 كتب عن جدولك الزمني المخطط له! 🚀" else "You're 3 books ahead of schedule! Keep the momentum going.",
                    fontSize = 12.sp,
                    color = KhiterTextSecondary
                )
            }
        }

        // Achievements / Badges
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = if (isArabic) "الأوسمة والجوائز المحققة" else "Unlocked Badges & Milestones",
                    fontFamily = KhiterSerif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterTextPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                val badges = listOf(
                    Triple("Poetry Connoisseur", "Read 500+ stanzas of classical verse", Icons.Default.MenuBook),
                    Triple("Midnight Scholar", "Read past 1:00 AM for 7 consecutive days", Icons.Default.Timer),
                    Triple("Polyglot Reader", "Finished titles in both Arabic and English", Icons.Default.AutoAwesome)
                )

                badges.forEach { (name, desc, icon) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(KhiterDarkSurfaceElevated)
                            .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(KhiterGold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = KhiterGold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = KhiterTextPrimary)
                            Text(text = desc, fontSize = 11.sp, color = KhiterTextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WrappedStatBox(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(KhiterDarkBackground.copy(alpha = 0.8f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, fontSize = 10.sp, color = KhiterTextMuted)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = subtitle, fontSize = 10.sp, color = KhiterTextSecondary)
    }
}
