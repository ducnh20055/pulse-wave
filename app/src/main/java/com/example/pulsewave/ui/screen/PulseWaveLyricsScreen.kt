package com.example.pulsewave.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pulsewave.data.LyricLine
import com.example.pulsewave.data.Song
import com.example.pulsewave.data.formattedDuration
import com.example.pulsewave.ui.CoverArtworkBox
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun PulseWaveLyricsScreen(
    song: Song,
    currentPositionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    isBuffering: Boolean,
    lyricsLines: List<LyricLine>,
    isSynced: Boolean,
    plainLyrics: String,
    isLoadingLyrics: Boolean,
    onClose: () -> Unit,
    onSeekToMs: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
    lyricOffsetMs: Long = 300L,
    onAdjustLyricOffset: (Long) -> Unit = {},
    onResetLyricOffset: () -> Unit = {}
) {
    val electricViolet = Color(0xFF7C3AED)
    val cyanGlow = Color(0xFF06B6D4)

    val listState = rememberLazyListState()
    var userScrolledRecently by remember { mutableStateOf(false) }
    var forcedPositionMs by remember { mutableStateOf<Long?>(null) }
    var lastKnownPos by remember { mutableLongStateOf(currentPositionMs) }
    var showSpeedDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentPositionMs) {
        if (Math.abs(currentPositionMs - lastKnownPos) > 1000L) {
            forcedPositionMs = null
        }
        lastKnownPos = currentPositionMs
    }

    val displayPositionMs = forcedPositionMs ?: currentPositionMs

    // Apply lead offset compensation to synchronize lyrics with audio playback
    val activeIndex = remember(displayPositionMs, lyricsLines, lyricOffsetMs) {
        if (!isSynced || lyricsLines.isEmpty()) -1
        else {
            val adjustedPos = displayPositionMs + lyricOffsetMs
            lyricsLines.indexOfLast { it.timeMillis <= adjustedPos }
        }
    }

    if (listState.isScrollInProgress) {
        userScrolledRecently = true
    }

    LaunchedEffect(userScrolledRecently) {
        if (userScrolledRecently) {
            delay(3000L)
            userScrolledRecently = false
        }
    }

    var previousActiveIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && !userScrolledRecently && lyricsLines.isNotEmpty()) {
            val isBigJump = previousActiveIndex < 0 || Math.abs(activeIndex - previousActiveIndex) > 2
            previousActiveIndex = activeIndex

            if (isBigJump) {
                listState.scrollToItem(
                    index = activeIndex,
                    scrollOffset = -220
                )
            } else {
                listState.animateScrollToItem(
                    index = activeIndex,
                    scrollOffset = -220
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08090F))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            electricViolet.copy(alpha = 0.35f),
                            cyanGlow.copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        center = Offset(500f, 300f),
                        radius = 1200f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    CoverArtworkBox(
                        colors = song.coverColors,
                        title = song.title,
                        isBannerStyle = false,
                        artworkUrl = song.thumbnailUrl.takeIf { it.isNotBlank() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = song.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isSynced && lyricsLines.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (lyricOffsetMs != 300L) cyanGlow.copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.12f)
                                )
                                .border(
                                    1.dp,
                                    if (lyricOffsetMs != 300L) cyanGlow else Color.White.copy(alpha = 0.22f),
                                    CircleShape
                                )
                                .clickable { showSpeedDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Tốc độ lời",
                                tint = if (lyricOffsetMs != 300L) cyanGlow else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Đóng",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Lyrics List Box (No Intro Badge)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                if (isLoadingLyrics) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = cyanGlow)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Đang tải lời bài hát...",
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 14.sp
                        )
                    }
                } else if (isSynced && lyricsLines.isNotEmpty()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        itemsIndexed(lyricsLines) { index, line ->
                            val isActive = index == activeIndex
                            val isPast = index < activeIndex

                            val targetScale = if (isActive) 1.06f else 0.97f
                            val scale by animateFloatAsState(
                                targetValue = targetScale,
                                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                                label = "scale"
                            )

                            val targetAlpha = when {
                                isActive -> 1.00f
                                isPast -> 0.36f
                                else -> 0.64f
                            }
                            val alpha by animateFloatAsState(
                                targetValue = targetAlpha,
                                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                                label = "alpha"
                            )

                            val targetColor = if (isActive) Color.White else Color.White.copy(alpha = 0.70f)
                            val textColor by animateColorAsState(
                                targetValue = targetColor,
                                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing),
                                label = "textColor"
                            )

                            Text(
                                text = line.text.ifBlank { "..." },
                                color = textColor,
                                fontSize = if (isActive) 24.sp else 21.sp,
                                fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(scale)
                                    .alpha(alpha)
                                    .clickable {
                                        userScrolledRecently = true
                                        val targetSeekMs = (line.timeMillis - lyricOffsetMs).coerceAtLeast(0L)
                                        forcedPositionMs = targetSeekMs
                                        onSeekToMs(targetSeekMs)
                                    }
                                    .padding(horizontal = 16.dp)
                            )
                        }
                    }
                } else if (plainLyrics.isNotBlank()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = plainLyrics,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 18.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Không có lời bài hát",
                            color = Color.White.copy(alpha = 0.50f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Bottom Player Control Panel inside Lyrics Screen
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Seek Bar progress
                val safeDuration = durationMs.coerceAtLeast(1L)
                val progress = (displayPositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = cyanGlow,
                    trackColor = Color.White.copy(alpha = 0.15f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatPlaybackSeconds((displayPositionMs / 1000L).toInt()),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                    Text(
                        text = formatPlaybackSeconds((durationMs / 1000L).toInt()),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onPrevClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastRewind,
                            contentDescription = "Bài trước",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(electricViolet, cyanGlow)))
                            .clickable { onTogglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Tạm dừng" else "Phát",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onNextClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Bài tiếp",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }

    if (showSpeedDialog) {
        LyricSpeedDialog(
            lyricOffsetMs = lyricOffsetMs,
            onAdjust = { onAdjustLyricOffset(it) },
            onReset = { onResetLyricOffset() },
            onDismiss = { showSpeedDialog = false }
        )
    }
}

@Composable
private fun LyricSpeedDialog(
    lyricOffsetMs: Long,
    onAdjust: (Long) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val cyanGlow = Color(0xFF06B6D4)
    val electricViolet = Color(0xFF7C3AED)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF131522),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = cyanGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Điều chỉnh tốc độ lời",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "Tăng hoặc giảm độ trễ để lời hiển thị khớp chuẩn theo điệu nhạc.",
                    color = Color.White.copy(alpha = 0.70f),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                // Current Speed Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF181B2C))
                        .border(1.dp, electricViolet.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    val offsetStr = if (lyricOffsetMs >= 0) "+${lyricOffsetMs}ms" else "${lyricOffsetMs}ms"
                    Text(
                        text = "Độ trễ hiện tại: $offsetStr",
                        color = cyanGlow,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Adjustment Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                            .clickable { onAdjust(-200L) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lời chậm lại (-0.2s)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(electricViolet, cyanGlow)))
                            .clickable { onAdjust(200L) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Lời nhanh hơn (+0.2s)",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Reset Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                        .clickable { onReset() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Đặt lại mặc định chuẩn (+300ms)",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun formatPlaybackSeconds(totalSeconds: Int): String {
    val safeSec = totalSeconds.coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", safeSec / 60, safeSec % 60)
}
