package com.example.funzy.learning

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.funzy.MainActivity
import com.example.funzy.R
import com.example.funzy.repository.GameRepository

class LearningGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LearningGameScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningGameScreen() {
    val context = LocalContext.current
    val games = GameRepository.list

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🌟 ", fontSize = 20.sp, color = Color.White)
                        Text(
                            text = "FunZy",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                        context.startActivity(intent)
                        (context as? ComponentActivity)?.finish()
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF4A90E2)
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE8F4FD), Color(0xFFD1E8F7))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(games) { game ->
                LearningGameItemRow(
                    iconRes = game.iconRes,
                    label = game.name
                ) {
                    val intent = Intent(context, game.activityClass)
                    context.startActivity(intent)
                }
            }
        }
    }
}

@Composable
fun LearningGameItemRow(
    iconRes: Int,
    label: String,
    onClick: () -> Unit
) {
    // Màu sắc gradient cho từng item dựa trên label
    val gradientColors = when {
        label.contains("Chữ", ignoreCase = true) -> listOf(Color(0xFFFF6B6B), Color(0xFFFF8E8E))
        label.contains("Số", ignoreCase = true) || label.contains("Đếm", ignoreCase = true) -> listOf(Color(0xFF4ECDC4), Color(0xFF6EE7DE))
        label.contains("Ghép", ignoreCase = true) || label.contains("Nhớ", ignoreCase = true) -> listOf(Color(0xFFFFB347), Color(0xFFFFCC66))
        else -> listOf(Color(0xFF4A90E2), Color(0xFF5D9CEC))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Card chính với gradient và shadow
        Card(
            shape = RoundedCornerShape(32.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(gradientColors),
                        shape = RoundedCornerShape(32.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icon tròn to
                    Surface(
                        modifier = Modifier
                            .size(200.dp)
                            .shadow(16.dp, CircleShape),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 8.dp
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = label,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(28.dp))
                            )
                            // Khung viền trang trí
                            Box(
                                modifier = Modifier
                                    .size(200.dp)
                                    .clip(CircleShape)
                                    .border(4.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tên game với nền mờ
                    Surface(
                        shape = RoundedCornerShape(40.dp),
                        color = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Mô tả nhỏ
                    Text(
                        text = when {
                            label.contains("Chữ", ignoreCase = true) -> "📖 Học bảng chữ cái vui nhộn"
                            label.contains("Số", ignoreCase = true) || label.contains("Đếm", ignoreCase = true) -> "🔢 Học đếm số cùng hình ảnh"
                            label.contains("Ghép", ignoreCase = true) || label.contains("Nhớ", ignoreCase = true) -> "🧠 Rèn luyện trí nhớ"
                            else -> "🎉 Chơi và học mỗi ngày"
                        },
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Nút bắt đầu
                    Surface(
                        shape = RoundedCornerShape(40.dp),
                        color = Color.White,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Bắt đầu ngay",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = gradientColors.first()
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "▶",
                                fontSize = 18.sp,
                                color = gradientColors.first()
                            )
                        }
                    }
                }
            }
        }
    }
}