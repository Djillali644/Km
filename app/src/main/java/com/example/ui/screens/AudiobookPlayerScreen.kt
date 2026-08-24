package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import com.example.ui.theme.KhiterDarkSurfaceElevated
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldDark
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary
import com.example.ui.viewmodel.AudiobookState

@Composable
fun AudiobookPlayerScreen(
    book: Book,
    audiobookState: AudiobookState,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (seconds: Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSleepTimerChange: (Int) -> Unit,
    onSwitchToEbook: () -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showSleepMenu by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "wave")
    val waveAnim by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF161F33),
                        KhiterDarkBackground,
                        Color(0xFF070A12)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("audiobook_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = KhiterTextPrimary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isArabic) "مشغل الكتب الصوتية" else "AUDIOBOOK PLAYER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Whispersync Enabled",
                    fontSize = 10.sp,
                    color = KhiterTextMuted
                )
            }

            IconButton(onClick = onSwitchToEbook) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Switch to Text",
                    tint = KhiterGoldLight
                )
            }
        }

        // Book Cover Art with Vinyl Glow
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(KhiterDarkCard)
                .border(2.dp, KhiterGold.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }

        // Title and Narrator Info
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Text(
                text = if (isArabic && book.titleArabic.isNotBlank()) book.titleArabic else book.title,
                fontFamily = KhiterSerif,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = KhiterTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (isArabic && book.authorArabic.isNotBlank()) book.authorArabic else book.author,
                fontSize = 14.sp,
                color = KhiterTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (book.narrator.isNotBlank()) {
                Text(
                    text = "${if (isArabic) "بصوت الراوي:" else "Narrated by"} ${book.narrator}",
                    fontSize = 12.sp,
                    color = KhiterGold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Dynamic Waveform Audio Visualizer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val heights = listOf(12, 24, 18, 32, 28, 16, 36, 22, 14, 30, 20, 26, 15, 34, 18, 22, 16, 28, 14, 20)
            heights.forEachIndexed { index, h ->
                val dynamicH = if (audiobookState.isPlaying) {
                    ((h * (if (index % 2 == 0) waveAnim else (1.3f - waveAnim))).coerceIn(6f, 36f)).dp
                } else {
                    (h * 0.4f).dp
                }
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(dynamicH)
                        .clip(RoundedCornerShape(1.5.dp))
                        .background(if (index < 10) KhiterGold else KhiterDarkBorder)
                )
            }
        }

        // Progress Slider & Timestamps
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            val totalSeconds = if (book.audioDurationMinutes > 0) book.audioDurationMinutes * 60 else 14400
            val currentSeconds = audiobookState.currentPositionSeconds.coerceIn(0, totalSeconds)

            Slider(
                value = currentSeconds.toFloat(),
                onValueChange = { /* seek */ },
                valueRange = 0f..totalSeconds.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = KhiterGold,
                    activeTrackColor = KhiterGold,
                    inactiveTrackColor = KhiterDarkBorder
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatTime(currentSeconds),
                    fontSize = 11.sp,
                    color = KhiterTextSecondary
                )
                Text(
                    text = "-${formatTime(totalSeconds - currentSeconds)}",
                    fontSize = 11.sp,
                    color = KhiterTextMuted
                )
            }
        }

        // Main Player Controls (15s back, Play/Pause, 15s forward)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onSeek(-15) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Replay10,
                    contentDescription = "Rewind 15s",
                    tint = KhiterTextPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Big Gold Play/Pause Button
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(KhiterGold)
                    .clickable { onTogglePlay() }
                    .testTag("audiobook_play_pause_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (audiobookState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (audiobookState.isPlaying) "Pause" else "Play",
                    tint = Color.Black,
                    modifier = Modifier.size(38.dp)
                )
            }

            IconButton(
                onClick = { onSeek(15) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Forward10,
                    contentDescription = "Forward 15s",
                    tint = KhiterTextPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Bottom Auxiliary Controls (Speed, Sleep Timer, Sync)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(KhiterDarkSurfaceElevated)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Speed button
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showSpeedMenu = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Speed, contentDescription = "Speed", tint = KhiterGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${audiobookState.playbackSpeed}x", color = KhiterGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                DropdownMenu(
                    expanded = showSpeedMenu,
                    onDismissRequest = { showSpeedMenu = false }
                ) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f).forEach { speed ->
                        DropdownMenuItem(
                            text = { Text("${speed}x") },
                            onClick = {
                                onSpeedChange(speed)
                                showSpeedMenu = false
                            }
                        )
                    }
                }
            }

            // Sleep Timer
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showSleepMenu = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.NightsStay, contentDescription = "Sleep Timer", tint = KhiterTextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (audiobookState.sleepTimerMinutes > 0) "${audiobookState.sleepTimerMinutes}m" else if (isArabic) "مؤقت النوم" else "Sleep",
                        color = KhiterTextSecondary,
                        fontSize = 12.sp
                    )
                }

                DropdownMenu(
                    expanded = showSleepMenu,
                    onDismissRequest = { showSleepMenu = false }
                ) {
                    listOf(0 to "Off", 15 to "15 minutes", 30 to "30 minutes", 45 to "45 minutes", 60 to "End of Chapter").forEach { (mins, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                onSleepTimerChange(mins)
                                showSleepMenu = false
                            }
                        )
                    }
                }
            }

            // Whispersync Indicator
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSwitchToEbook() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.Sync, contentDescription = "Sync", tint = KhiterGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Sync Ebook", color = KhiterTextPrimary, fontSize = 12.sp)
            }
        }
    }
}

private fun formatTime(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
