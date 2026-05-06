package com.example.funzy.learning

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

class AlphabetGameActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Khởi tạo TextToSpeech để đọc chữ cái
        tts = TextToSpeech(this) { status ->
            if (status != TextToSpeech.ERROR) {
                tts?.language = Locale("vi", "VN") // Giọng tiếng Việt
            }
        }

        setContent {
            AlphabetGameScreen(onPlaySound = { text ->
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            })
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlphabetGameScreen(onPlaySound: (String) -> Unit) {
    val context = LocalContext.current

    // Danh sách chữ cái (Làm cứng trong code)
    val alphabetList = remember { ('A'..'Z').map { it.toString() } + listOf("Ă", "Â", "Đ", "Ê", "Ô", "Ơ", "Ư") }

    // Trạng thái chữ cái hiện tại
    var currentIndex by remember { mutableStateOf(0) }
    val currentLetter = alphabetList[currentIndex]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bé Học Chữ Cái", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF00BAFF))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFADECFF)), // Nền xanh nhạt giống game cũ
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // --- CARD CHỮ CÁI TO ĐÙNG ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(24.dp),
                shape = RoundedCornerShape(40.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = currentLetter,
                        fontSize = 200.sp, // Kích thước cực đại cho bé dễ nhìn
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE91E63) // Màu hồng nổi bật
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // --- NÚT LOA TO ĐÙNG ---
            Button(
                onClick = { onPlaySound(currentLetter) },
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                elevation = ButtonDefaults.buttonElevation(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Nghe âm",
                    modifier = Modifier.size(64.dp),
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- NÚT ĐIỀU HƯỚNG ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0
                ) {
                    Text("Chữ trước")
                }

                Button(
                    onClick = {
                        if (currentIndex < alphabetList.size - 1) {
                            currentIndex++
                        } else {
                            currentIndex = 0 // Quay lại chữ A khi hết
                        }
                    }
                ) {
                    Text(if (currentIndex < alphabetList.size - 1) "Chữ tiếp theo" else "Học lại từ đầu")
                }
            }
        }
    }
}