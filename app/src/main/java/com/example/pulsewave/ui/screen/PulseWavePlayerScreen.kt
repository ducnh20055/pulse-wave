package com.example.pulsewave.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.media3.common.Player
import com.example.pulsewave.data.Song
import com.example.pulsewave.data.SongSourceType
import com.example.pulsewave.data.formatDurationMs
import com.example.pulsewave.data.hotHitSeedSongs
import com.example.pulsewave.ui.CoverArtworkBox
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

private val waveformAmplitudes = List(56) { idx ->
    val norm = idx / 55f
    val envelope = 0.24f + 0.76f * sin(norm * Math.PI).toFloat()
    val wave = abs(sin(idx * 0.65f)) * 0.65f + abs(sin(idx * 1.35f + 0.8f)) * 0.35f
    (0.15f + 0.85f * envelope * wave).coerceIn(0.14f, 1f)
}

@Composable
private fun GlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 40.dp,
    iconSize: Dp = 18.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.10f)
                    )
                ),
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.94f),
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun WaveformScrubber(
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(progress) }
    val displayProgress = if (isDragging) dragProgress else progress.coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    val fraction = (offset.x / width).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        dragProgress = (offset.x / width).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        dragProgress = (change.position.x / width).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        isDragging = false
                        onSeek(dragProgress)
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            }
    ) {
        val count = waveformAmplitudes.size
        val slotWidth = size.width / count
        val barWidth = (slotWidth * 0.44f).coerceAtLeast(2.2.dp.toPx())
        val maxBarHeight = size.height * 0.90f
        val minBarHeight = size.height * 0.14f
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val itemProgress = i.toFloat() / (count - 1).coerceAtLeast(1)
            val active = itemProgress <= displayProgress
            val amp = waveformAmplitudes[i]
            val barHeight = minBarHeight + (maxBarHeight - minBarHeight) * amp
            val x = i * slotWidth + (slotWidth - barWidth) / 2f
            val y = centerY - barHeight / 2f

            drawRoundRect(
                color = if (active) Color(0xFF06B6D4) else Color.White.copy(alpha = 0.30f),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun PlaybackSpeedDialog(
    playbackSpeed: Float,
    onSpeedChange: (Float) -> Unit,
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
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = cyanGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Tốc độ phát nhạc",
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

                // Current Speed Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF181B2C))
                        .border(1.dp, electricViolet.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Speed: ${formatSpeedLabel(playbackSpeed)}",
                        color = cyanGlow,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Slider from 0.5 to 3.0
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Slider(
                        value = playbackSpeed.coerceIn(0.5f, 3.0f),
                        onValueChange = { onSpeedChange(it) },
                        valueRange = 0.5f..3.0f,
                        steps = 24,
                        colors = SliderDefaults.colors(
                            thumbColor = cyanGlow,
                            activeTrackColor = cyanGlow,
                            inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "0.5x", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text(text = "1.0x", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text(text = "2.0x", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                        Text(text = "3.0x", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    }
                }

                // Preset Buttons Row
                val presets = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    presets.forEach { preset ->
                        val isSelected = abs(playbackSpeed - preset) < 0.05f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) cyanGlow else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (isSelected) cyanGlow else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                .clickable { onSpeedChange(preset) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatSpeedLabel(preset),
                                color = if (isSelected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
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
                        .clickable { onSpeedChange(1.0f) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Đặt lại mặc định (1x)",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun PulseWavePlayerScreen(
    song: Song = hotHitSeedSongs.first(),
    isPlaying: Boolean = true,
    isBuffering: Boolean = false,
    progress: Float = 0f,
    currentPositionMs: Long = 0L,
    durationMs: Long = song.durationMs,
    isLiked: Boolean = false,
    isShuffleEnabled: Boolean = false,
    repeatMode: Int = Player.REPEAT_MODE_OFF,
    playbackSpeed: Float = 1.0f,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onTogglePlay: () -> Unit = {},
    onSeek: (Float) -> Unit = {},
    onPrevClick: () -> Unit = {},
    onNextClick: () -> Unit = {},
    onToggleShuffle: () -> Unit = {},
    onToggleRepeat: () -> Unit = {},
    onToggleLike: () -> Unit = {},
    onLyricsClick: () -> Unit = {},
    onCycleSpeed: () -> Unit = {},
    onSpeedChange: (Float) -> Unit = {}
) {
    val electricViolet = Color(0xFF7C3AED)
    val cyanGlow = Color(0xFF06B6D4)
    val coralPink = Color(0xFFF43F5E)

    var showSpeedDialog by remember { mutableStateOf(false) }

    val effectiveDurationMs = if (durationMs > 0L) durationMs else song.durationMs.coerceAtLeast(1_000L)
    val effectiveDurationSec = (effectiveDurationMs / 1000L).toInt().coerceAtLeast(1)
    val elapsedSec = if (currentPositionMs > 0L) {
        (currentPositionMs / 1000L).toInt().coerceIn(0, effectiveDurationSec)
    } else {
        (progress.coerceIn(0f, 1f) * effectiveDurationSec).toInt()
    }

    val elapsedText = formatPlaybackSeconds(elapsedSec)
    val totalDurationText = formatDurationMs(effectiveDurationMs)

    val sourceTag = when (song.sourceType) {
        SongSourceType.YOUTUBE_FULL -> "Full Hi-Fi Stream"
        SongSourceType.DEEZER_FALLBACK -> "Deezer 30s Preview"
        SongSourceType.LOCAL_FALLBACK -> "Local Fallback"
        else -> "Audio Stream"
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
                            song.coverColors.firstOrNull()?.copy(alpha = 0.38f) ?: electricViolet.copy(alpha = 0.38f),
                            song.coverColors.getOrNull(1)?.copy(alpha = 0.16f) ?: cyanGlow.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(500f, 250f),
                        radius = 900f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBackIos,
                    contentDescription = "Trở về",
                    onClick = { onBackClick() }
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "ĐANG PHÁT TỪ PLAYLIST",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = sourceTag,
                        color = cyanGlow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                GlassCircleIconButton(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Chia sẻ",
                    onClick = { onShareClick() }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .shadow(28.dp, RoundedCornerShape(32.dp), spotColor = electricViolet.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CoverArtworkBox(
                        colors = song.coverColors,
                        title = song.title,
                        isBannerStyle = false,
                        artworkUrl = song.thumbnailUrl.takeIf { it.isNotBlank() },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = song.title,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = song.artist,
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable { onToggleLike() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Yêu thích",
                            tint = if (isLiked) coralPink else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WaveformScrubber(
                    progress = progress,
                    onSeek = onSeek
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = elapsedText,
                        color = Color.White.copy(alpha = 0.70f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = totalDurationText,
                        color = Color.White.copy(alpha = 0.70f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (abs(playbackSpeed - 1.0f) > 0.05f) {
                                    cyanGlow.copy(alpha = 0.28f)
                                } else {
                                    Color.White.copy(alpha = 0.12f)
                                }
                            )
                            .border(
                                1.dp,
                                if (abs(playbackSpeed - 1.0f) > 0.05f) cyanGlow else Color.White.copy(alpha = 0.25f),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { showSpeedDialog = true }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Speed: ${formatSpeedLabel(playbackSpeed)}",
                            color = if (abs(playbackSpeed - 1.0f) > 0.05f) cyanGlow else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Phát ngẫu nhiên",
                        tint = if (isShuffleEnabled) cyanGlow else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier
                            .size(26.dp)
                            .clickable { onToggleShuffle() }
                    )

                    GlassCircleIconButton(
                        icon = Icons.Rounded.FastRewind,
                        contentDescription = "Bài trước",
                        onClick = { onPrevClick() },
                        size = 46.dp,
                        iconSize = 22.dp
                    )

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(16.dp, CircleShape, spotColor = cyanGlow.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(colors = listOf(electricViolet, cyanGlow))
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable { onTogglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering && !isPlaying) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = Color.White,
                                strokeWidth = 3.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Tạm dừng" else "Phát",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    GlassCircleIconButton(
                        icon = Icons.Rounded.FastForward,
                        contentDescription = "Bài tiếp",
                        onClick = { onNextClick() },
                        size = 46.dp,
                        iconSize = 22.dp
                    )

                    val repeatIcon = when (repeatMode) {
                        Player.REPEAT_MODE_ONE -> Icons.Rounded.RepeatOne
                        Player.REPEAT_MODE_ALL -> Icons.Rounded.Repeat
                        else -> Icons.Rounded.Repeat
                    }
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = "Lặp lại",
                        tint = if (repeatMode != Player.REPEAT_MODE_OFF) cyanGlow else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier
                            .size(26.dp)
                            .clickable { onToggleRepeat() }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                        .clickable { onLyricsClick() }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Lời bài hát",
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showSpeedDialog) {
        PlaybackSpeedDialog(
            playbackSpeed = playbackSpeed,
            onSpeedChange = { onSpeedChange(it) },
            onDismiss = { showSpeedDialog = false }
        )
    }
}

private fun formatPlaybackSeconds(totalSeconds: Int): String {
    val safeSec = totalSeconds.coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", safeSec / 60, safeSec % 60)
}

private fun formatSpeedLabel(speed: Float): String {
    return if (abs(speed - speed.toInt().toFloat()) < 0.01f) {
        "${speed.toInt()}x"
    } else {
        String.format(Locale.getDefault(), "%.2fx", speed).trimEnd('0').trimEnd('.')
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "PulseWave Player Screen")
@Composable
fun PulseWavePlayerScreenPreview() {
    PulseWavePlayerScreen(
        song = hotHitSeedSongs.first(),
        onSpeedChange = {}
    )
}
