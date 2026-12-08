package com.example.pulsewave.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SdCard
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pulsewave.data.AuthUser
import com.example.pulsewave.ui.PulseWaveFloatingNavBar

@Composable
fun PulseWaveProfileScreen(
    currentUser: AuthUser?,
    isGuest: Boolean,
    selectedTheme: String = "Deep Dark",
    onUpdateProfile: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onSignInClick: () -> Unit,
    onSelectTheme: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    showBottomNavBar: Boolean = true,
    bottomContentPadding: Dp = 156.dp
) {
    var activeTheme by remember(selectedTheme) { mutableStateOf(selectedTheme) }

    val (primaryThemeColor, secondaryThemeColor) = when {
        activeTheme.contains("Cyberpunk", ignoreCase = true) -> Pair(Color(0xFFEC4899), Color(0xFF06B6D4))
        activeTheme.contains("Obsidian", ignoreCase = true) -> Pair(Color(0xFF10B981), Color(0xFF6366F1))
        else -> Pair(Color(0xFF7C3AED), Color(0xFF06B6D4))
    }

    val coralPink = Color(0xFFEF4444)
    val darkCardBg = Color(0xFF131522)
    val cardBorder = Color(0xFF2A2F45)
    val inputBg = Color(0xFF141724)
    val textSubtle = Color(0xFF9CA3AF)

    val context = LocalContext.current
    var nameInput by remember(currentUser?.displayName) { mutableStateOf(currentUser?.displayName ?: "") }
    var isEditingName by remember { mutableStateOf(false) }

    var audioQuality by remember { mutableStateOf("Tuyệt hảo (320 kbps)") }
    var cacheSizeText by remember { mutableStateOf("Dung lượng bộ nhớ: 42.5 MB") }

    var showAudioQualityDialog by remember { mutableStateOf(false) }
    var showCacheDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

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
                            primaryThemeColor.copy(alpha = 0.25f),
                            secondaryThemeColor.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(300f, 150f),
                        radius = 850f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Profile",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )

            // Profile Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(darkCardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(primaryThemeColor, secondaryThemeColor)))
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF181B2C)),
                    contentAlignment = Alignment.Center
                ) {
                    val avatarUrl = currentUser?.avatarUrl
                    val initialLetter = (currentUser?.displayName?.trim()?.firstOrNull() ?: if (isGuest) 'K' else 'U').uppercase()

                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(primaryThemeColor, secondaryThemeColor))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initialLetter,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (isEditingName) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                placeholder = { Text("Tên hiển thị", color = Color(0xFF6B7280)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = inputBg,
                                    unfocusedContainerColor = inputBg,
                                    focusedBorderColor = primaryThemeColor,
                                    unfocusedBorderColor = cardBorder,
                                    focusedTextColor = Color(0xFFF9FAFB),
                                    unfocusedTextColor = Color(0xFFF9FAFB)
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(listOf(primaryThemeColor, secondaryThemeColor)))
                                    .clickable {
                                        if (nameInput.isNotBlank()) {
                                            isEditingName = false
                                            onUpdateProfile(nameInput.trim(), currentUser?.avatarUrl ?: "")
                                            Toast.makeText(context, "Đã cập nhật tên thành công!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Lưu", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1E2338))
                                    .border(1.dp, Color(0xFF2A3048), RoundedCornerShape(10.dp))
                                    .clickable {
                                        nameInput = currentUser?.displayName ?: ""
                                        isEditingName = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Hủy", tint = textSubtle, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentUser?.displayName ?: (if (isGuest) "Khách" else "Người dùng"),
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!isGuest) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .clickable { isEditingName = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Sửa tên",
                                        tint = secondaryThemeColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = currentUser?.email ?: "guest@pulsewave.local",
                        color = textSubtle,
                        fontSize = 12.sp
                    )
                }
            }

            // App Settings Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(darkCardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Cài đặt ứng dụng",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )

                ProfileSettingRow(
                    icon = Icons.Rounded.Equalizer,
                    iconTint = primaryThemeColor,
                    title = "Chất lượng âm thanh",
                    subtitle = audioQuality,
                    onClick = { showAudioQualityDialog = true }
                )

                ProfileSettingRow(
                    icon = Icons.Rounded.SdCard,
                    iconTint = secondaryThemeColor,
                    title = "Bộ nhớ đệm (Cache)",
                    subtitle = cacheSizeText,
                    onClick = { showCacheDialog = true }
                )

                ProfileSettingRow(
                    icon = Icons.Rounded.Palette,
                    iconTint = Color(0xFFEC4899),
                    title = "Giao diện & Chủ đề",
                    subtitle = activeTheme,
                    onClick = { showThemeDialog = true }
                )

                ProfileSettingRow(
                    icon = Icons.Rounded.Security,
                    iconTint = Color(0xFF10B981),
                    title = "Quyền riêng tư & Bảo mật",
                    subtitle = "Bảo vệ thông tin tài khoản",
                    onClick = { showPrivacyDialog = true }
                )
            }

            // Red Logout Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isGuest) {
                            Brush.horizontalGradient(listOf(primaryThemeColor, secondaryThemeColor))
                        } else {
                            Brush.horizontalGradient(listOf(coralPink, Color(0xFFDC2626)))
                        }
                    )
                    .clickable {
                        if (isGuest) onSignInClick() else onSignOut()
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isGuest) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = if (isGuest) "Đăng nhập / Đăng ký" else "Đăng xuất tài khoản",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(bottomContentPadding.coerceAtLeast(180.dp)))
        }

        if (showBottomNavBar) {
            PulseWaveFloatingNavBar(
                selectedNavIndex = 3,
                onTabSelected = { index -> onNavigateTab(index) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }

    // Dialogs
    if (showAudioQualityDialog) {
        AudioQualityDialog(
            currentQuality = audioQuality,
            onSelectQuality = { q ->
                audioQuality = q
                showAudioQualityDialog = false
                Toast.makeText(context, "Đã chuyển chất lượng: $q", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAudioQualityDialog = false }
        )
    }

    if (showCacheDialog) {
        CacheDialog(
            cacheSize = cacheSizeText,
            onClearCache = {
                cacheSizeText = "Dung lượng bộ nhớ: 0 KB"
                showCacheDialog = false
                Toast.makeText(context, "Đã xóa sạch bộ nhớ đệm thành công!", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCacheDialog = false }
        )
    }

    if (showThemeDialog) {
        ThemeDialog(
            currentTheme = activeTheme,
            onSelectTheme = { t ->
                activeTheme = t
                onSelectTheme(t)
                showThemeDialog = false
                Toast.makeText(context, "Đã áp dụng chủ đề: $t", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showPrivacyDialog) {
        PrivacyDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun AudioQualityDialog(
    currentQuality: String,
    onSelectQuality: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cyanGlow = Color(0xFF06B6D4)
    val qualities = listOf("Tuyệt hảo (320 kbps)", "Tiêu chuẩn (160 kbps)", "Tiết kiệm dữ liệu (96 kbps)")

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
                Text(text = "Chọn chất lượng âm thanh", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    qualities.forEach { q ->
                        val isSelected = q == currentQuality
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) cyanGlow.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
                                .border(1.dp, if (isSelected) cyanGlow else Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                .clickable { onSelectQuality(q) }
                                .padding(14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(text = q, color = if (isSelected) cyanGlow else Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CacheDialog(
    cacheSize: String,
    onClearCache: () -> Unit,
    onDismiss: () -> Unit
) {
    val coralPink = Color(0xFFEF4444)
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
                Text(text = "Bộ nhớ đệm (Cache)", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = "Dung lượng hiện tại: 42.5 MB. Bạn có muốn dọn dẹp bộ nhớ đệm để giải phóng không gian?", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, textAlign = TextAlign.Center)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(coralPink)
                            .clickable { onClearCache() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Xóa ngay", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Hủy", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeDialog(
    currentTheme: String,
    onSelectTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val electricViolet = Color(0xFF7C3AED)
    val themes = listOf(
        Triple("Deep Dark", Color(0xFF7C3AED), Color(0xFF06B6D4)),
        Triple("Neon Cyberpunk", Color(0xFFEC4899), Color(0xFF06B6D4)),
        Triple("Midnight Obsidian", Color(0xFF10B981), Color(0xFF6366F1))
    )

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
                Text(text = "Giao diện & Chủ đề", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    themes.forEach { (t, color1, color2) ->
                        val isSelected = t.equals(currentTheme, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) electricViolet.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.06f))
                                .border(1.dp, if (isSelected) electricViolet else Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                                .clickable { onSelectTheme(t) }
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(color1, color2)))
                                )
                                Text(
                                    text = t,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivacyDialog(onDismiss: () -> Unit) {
    val cyanGlow = Color(0xFF06B6D4)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF131522),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Quyền riêng tư & Bảo mật", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = "• PulseWave tuân thủ tiêu chuẩn bảo mật dữ liệu người dùng.\n• Không chia sẻ thông tin cá nhân với bên thứ ba.", color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(cyanGlow)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Đã hiểu", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun ProfileSettingRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
            Column {
                Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(text = subtitle, color = Color(0xFF9CA3AF), fontSize = 11.sp)
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF6B7280),
            modifier = Modifier.size(16.dp)
        )
    }
}
