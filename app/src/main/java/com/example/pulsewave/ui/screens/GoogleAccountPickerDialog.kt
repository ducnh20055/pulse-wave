package com.example.pulsewave.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pulsewave.ui.CoverArtworkBox

data class GoogleAccountOption(
    val email: String,
    val displayName: String,
    val avatarUrl: String
)

@Composable
fun GoogleAccountPickerDialog(
    onAccountSelected: (GoogleAccountOption) -> Unit,
    onDismiss: () -> Unit
) {
    val accounts = listOf(
        GoogleAccountOption("pulsewave.user@gmail.com", "Nguyễn Văn An", "https://api.dicebear.com/7.x/avataaars/svg?seed=an"),
        GoogleAccountOption("music.lover@gmail.com", "Trần Mai Linh", "https://api.dicebear.com/7.x/avataaars/svg?seed=linh"),
        GoogleAccountOption("admin.pulsewave@gmail.com", "PulseWave Member", "https://api.dicebear.com/7.x/avataaars/svg?seed=admin")
    )

    val electricViolet = Color(0xFF7C3AED)
    val cyanGlow = Color(0xFF06B6D4)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF131522),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Đăng nhập với Google",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Chọn tài khoản Google để tiếp tục đến PulseWave",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    accounts.forEach { acc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                                .clickable { onAccountSelected(acc) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(electricViolet, cyanGlow))),
                                contentAlignment = Alignment.Center
                            ) {
                                CoverArtworkBox(
                                    colors = listOf(electricViolet, cyanGlow),
                                    title = acc.displayName,
                                    isBannerStyle = false,
                                    artworkUrl = acc.avatarUrl,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = acc.displayName,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = acc.email,
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onDismiss() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Hủy",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
