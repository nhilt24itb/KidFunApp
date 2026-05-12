package com.example.funzy.ChatBot

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlinx.coroutines.launch
import java.util.Locale

data class Message(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

// ===== MÀU SẮC CHO TRẺ EM =====
private val KidBlue       = Color(0xFF29B6F6)
private val KidBlueDark   = Color(0xFF0288D1)
private val KidYellow     = Color(0xFFFFD54F)
private val KidYellowDark = Color(0xFFF9A825)
private val KidGreen      = Color(0xFF66BB6A)
private val KidPink       = Color(0xFFF48FB1)
private val KidPurple     = Color(0xFFCE93D8)
private val KidOrange     = Color(0xFFFFB74D)
private val BgTop         = Color(0xFFE3F2FD)
private val BgBottom      = Color(0xFFFFF9C4)
private val BotBubble     = Color(0xFFFFFFFF)
private val UserBubble    = Color(0xFF29B6F6)

class ChatbotActivity : ComponentActivity() {

    private lateinit var geminiAI: GeminiAI
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        geminiAI = GeminiAI()
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("vi", "VN")
            }
        }
        setContent {
            ChatScreen(
                geminiAI = geminiAI,
                tts = tts,
                onBackPressed = {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
            )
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
fun ChatScreen(
    geminiAI: GeminiAI,
    tts: TextToSpeech?,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val messageList = remember { mutableStateListOf<Message>() }
    var userInput by remember { mutableStateOf("") }
    var isWaitingForResponse by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    fun speakOut(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun addWelcomeMessage() {
        messageList.add(
            Message(
                content = "👋 Xin chào bạn nhỏ! Mình là KidBot 🤖\nBạn muốn hỏi mình điều gì nào? 😊",
                isUser = false
            )
        )
        speakOut("Xin chào bạn nhỏ! Mình là KidBot.")
    }

    fun sendMessage() {
        val content = userInput.trim()
        if (content.isEmpty()) {
            Toast.makeText(context, "Bạn chưa nhập gì cả 😅", Toast.LENGTH_SHORT).show()
            return
        }
        if (isWaitingForResponse) {
            Toast.makeText(context, "KidBot đang nghĩ... chờ xíu nhé! ⏳", Toast.LENGTH_SHORT).show()
            return
        }

        messageList.add(Message(content = content, isUser = true))
        userInput = ""

        messageList.add(Message(content = "🤔 Đang suy nghĩ...", isUser = false))

        scope.launch {
            listState.animateScrollToItem(messageList.size - 1)
        }

        isWaitingForResponse = true
        scope.launch {
            try {
                val reply = geminiAI.sendMessage(content)
                messageList.removeAt(messageList.size - 1)
                messageList.add(Message(content = reply, isUser = false))
                speakOut(reply)
                listState.animateScrollToItem(messageList.size - 1)
            } catch (e: Exception) {
                if (messageList.isNotEmpty() && messageList.last().content == "🤔 Đang suy nghĩ...") {
                    messageList.removeAt(messageList.size - 1)
                }
                messageList.add(
                    Message(content = "Ối! Có lỗi rồi, bạn thử lại nhé 😅", isUser = false)
                )
            } finally {
                isWaitingForResponse = false
            }
        }
    }

    LaunchedEffect(Unit) {
        addWelcomeMessage()
    }

    LaunchedEffect(messageList.size) {
        if (messageList.isNotEmpty()) listState.animateScrollToItem(messageList.size - 1)
    }

    // ===== LAYOUT CHÍNH =====
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(BgTop, BgBottom))
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ===== TOP BAR =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(KidBlue, KidPurple))
                    )
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Avatar bot
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(KidYellow)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤖", fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "KidBot",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "✨ Luôn sẵn sàng giúp bạn!",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // ===== DANH SÁCH TIN NHẮN =====
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messageList) { message ->
                    KidMessageBubble(message = message)
                }
            }

            // ===== INPUT AREA =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = userInput,
                        onValueChange = { userInput = it },
                        placeholder = {
                            Text(
                                "Hỏi KidBot nhé! 💬",
                                color = Color(0xFFB0BEC5),
                                fontSize = 16.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(28.dp)),
                        shape = RoundedCornerShape(28.dp),
                        enabled = !isWaitingForResponse,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KidBlue,
                            unfocusedBorderColor = Color(0xFFB3E5FC),
                            focusedLabelColor = KidBlue,
                            cursorColor = KidBlue,
                            focusedContainerColor = Color(0xFFF0FAFF),
                            unfocusedContainerColor = Color(0xFFF0FAFF)
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Nút GỬI hình tròn
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (userInput.isNotBlank() && !isWaitingForResponse)
                                    Brush.radialGradient(listOf(KidBlue, KidBlueDark))
                                else
                                    Brush.radialGradient(listOf(Color(0xFFCFD8DC), Color(0xFFB0BEC5)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = { sendMessage() },
                            enabled = userInput.isNotBlank() && !isWaitingForResponse,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (isWaitingForResponse) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    Icons.Default.Send,
                                    contentDescription = "Gửi",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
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
fun KidMessageBubble(message: Message) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        // Avatar bot ở trái
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(KidYellow)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🤖", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        // Bubble
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .shadow(
                    elevation = 3.dp,
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 20.dp
                    )
                )
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 20.dp
                    )
                )
                .background(
                    if (isUser)
                        Brush.horizontalGradient(listOf(KidBlue, KidBlueDark))
                    else
                        Brush.horizontalGradient(listOf(BotBubble, BotBubble))
                )
                .border(
                    width = if (isUser) 0.dp else 1.5.dp,
                    color = if (isUser) Color.Transparent else Color(0xFFB3E5FC),
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 20.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.content,
                color = if (isUser) Color.White else Color(0xFF212121),
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = if (isUser) FontWeight.Medium else FontWeight.Normal
            )
        }

        // Avatar user ở phải
        if (isUser) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(KidOrange)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("😊", fontSize = 18.sp)
            }
        }
    }
}
