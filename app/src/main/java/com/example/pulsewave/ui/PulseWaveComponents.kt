package com.example.pulsewave.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun CoverArtworkBox(
    colors: List<Color>,
    title: String,
    isBannerStyle: Boolean,
    modifier: Modifier = Modifier,
    artworkUrl: String? = null
) {
    val cornerRadius = if (isBannerStyle) 24.dp else 14.dp
    PulseWaveCoverImage(
        artworkUrl = artworkUrl,
        modifier = modifier,
        cornerRadius = cornerRadius,
        fallbackColors = colors
    )
}

@Composable
fun PulseWaveFloatingNavBar(
    selectedNavIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val electricViolet = Color(0xFF7C3AED)
    val cyanGlow = Color(0xFF06B6D4)

    Row(
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(64.dp)
            .clip(CircleShape)
            .background(Color(0xFF181B2A).copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val navIcons = listOf(
            Icons.Rounded.Home,
            Icons.Rounded.Search,
            Icons.Rounded.FavoriteBorder,
            Icons.Rounded.PersonOutline
        )

        navIcons.forEachIndexed { index, navIcon ->
            val selected = selectedNavIndex == index
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .then(
                        if (selected) {
                            Modifier.shadow(
                                elevation = 16.dp,
                                shape = CircleShape,
                                ambientColor = electricViolet,
                                spotColor = cyanGlow
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            Brush.linearGradient(
                                colors = listOf(
                                    electricViolet,
                                    Color(0xFF4F46E5),
                                    cyanGlow
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.Transparent)
                            )
                        }
                    )
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = navIcon,
                    contentDescription = null,
                    tint = if (selected) Color.White else Color(0xFFBAE6FD).copy(alpha = 0.72f),
                    modifier = Modifier.size(23.dp)
                )
            }
        }
    }
}
