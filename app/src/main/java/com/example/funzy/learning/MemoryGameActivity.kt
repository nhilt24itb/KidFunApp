package com.example.funzy.learning

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.funzy.R
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.MemoryViewModel

class MemoryGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MemoryGameScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryGameScreen(memoryViewModel: MemoryViewModel = viewModel()) {
    val context = LocalContext.current
    val isAdmin = remember { SessionManager.getInstance(context).isAdmin() }

    val cards by memoryViewModel.cards.collectAsState()
    val level by memoryViewModel.currentLevel.collectAsState()
    val isLoading by memoryViewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        memoryViewModel.prepareGame(1)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Màn Chơi: $level",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (isAdmin) {
                        IconButton(onClick = {
                            context.startActivity(Intent(context, ImageManagerActivity::class.java))
                        }) {
                            Icon(Icons.Default.Settings, "Settings", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF00BAFF))
            )
        }
    ) { padding ->
        // Box ngoài cùng dùng để căn giữa nội dung
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFADECFF)), // Nền xanh mây
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White)
            } else {
                // Sử dụng Column để bọc Grid, giúp Grid không bị tràn lên trên
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(
                            when (level) {
                                1 -> 2 // Màn 1: 2x2
                                2 -> 3 // Màn 2: 4x4
                                3 -> 4 // Màn 3: 6x6
                                else -> 4
                            }
                        ),

                        // Khống chế Grid chỉ chiếm không gian cần thiết để căn giữa
                        modifier = Modifier
                            .fillMaxWidth(if (level == 1) 0.7f else 0.95f) // Màn 1 ít thẻ thì thu nhỏ chiều rộng lại cho to thẻ
                            .wrapContentHeight(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = cards,
                            key = { it.id }
                        ) { card ->
                            MemoryCardItem(
                                card = card,
                                onClick = { memoryViewModel.onCardClick(card) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryCardItem(card: com.example.funzy.model.MemoryCard, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .aspectRatio(1f) // Luôn giữ thẻ hình vuông
            .fillMaxWidth()
            .clickable(enabled = !card.isFlipped && !card.isMatched) { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (card.isMatched) Color.White.copy(alpha = 0.5f) else Color.White
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (card.isFlipped || card.isMatched) {
                AsyncImage(
                    model = card.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop, // Ảnh lấp đầy thẻ
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                // Hình ảnh dấu hỏi khi chưa lật
                Image(
                    painter = painterResource(R.drawable.whatt),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(0.6f) // To vừa phải trong thẻ
                )
            }
        }
    }
}