package com.example.funzy.learning

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.funzy.R
import com.example.funzy.model.CountingQuestion
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.CountingViewModel

class CountingGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Truyền ViewModel vào đây
            CountingGameScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountingGameScreen(countingViewModel: CountingViewModel = viewModel()) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val isAdmin = remember { sessionManager.isAdmin() }

    // Quan sát dữ liệu từ ViewModel
    val questions by countingViewModel.questions.collectAsState()
    val isLoading by countingViewModel.isLoading.collectAsState()
    val errorMessage by countingViewModel.error.collectAsState()

    // Quản lý trạng thái trò chơi nội bộ
    var answer by remember { mutableStateOf("") }
    var remainingQuestions by remember { mutableStateOf<List<CountingQuestion>>(emptyList()) }
    var currentQuestion by remember { mutableStateOf<CountingQuestion?>(null) }
    var isFinished by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current




    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                println("🔄 Màn hình chính đã quay lại - Đang làm mới câu hỏi...")
                countingViewModel.fetchQuestions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 2. Log debug khi danh sách câu hỏi thay đổi
    LaunchedEffect(questions) {
        if (questions.isNotEmpty()) {
            println("🔄 Dữ liệu câu hỏi đã cập nhật: ${questions.size} câu")
            // Khởi tạo trò chơi khi có dữ liệu mới
            remainingQuestions = questions.shuffled()
            currentQuestion = remainingQuestions.firstOrNull()
        }
    }

    // 3. Xử lý lỗi nếu có
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            countingViewModel.clearError()
        }
    }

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
                        Text(" | Quản lý Câu hỏi", fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    if (isAdmin) {
                        IconButton(onClick = {
                            context.startActivity(Intent(context, QuestionListActivity::class.java))
                        }) {
                            Icon(Icons.Default.List, "Menu", tint = Color.White)
                        }
                    } else {
                        IconButton(onClick = {
                            val intent = Intent(context, LearningGameActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                            context.startActivity(intent)
                            (context as? ComponentActivity)?.finish()
                        }) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF00BAFF))
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFADECFF)))
        {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF00BAFF))
                }
                errorMessage != null -> {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 18.sp, // Sửa từ .dp thành .sp
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                isFinished -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🎉 Bé đã hoàn thành xuất sắc!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00BAFF))
                        Spacer(modifier = Modifier.height(25.dp))
                        Image(painter = painterResource(id = R.drawable.chucmung), contentDescription = null, modifier = Modifier.size(300.dp))
                        Button(onClick = { (context as? ComponentActivity)?.finish() }) {
                            Text("Quay về")
                        }
                    }
                }
                currentQuestion != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = currentQuestion!!.imageUrl,
                            contentDescription = "Câu hỏi",
                            modifier = Modifier.fillMaxWidth().height(250.dp),
                            placeholder = painterResource(R.drawable.docsach)
                        )
                        Text(text = currentQuestion!!.question, fontSize = 24.sp, fontWeight = FontWeight.Bold)

                        TextField(
                            value = answer,
                            onValueChange = { answer = it },
                            label = { Text("Nhập số") },
                            modifier = Modifier.width(180.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
                        )

                        Button(
                            onClick = {
                                if (answer.isNotBlank()) {
                                    if (answer == currentQuestion!!.answer) {
                                        Toast.makeText(context, "Chính xác!", Toast.LENGTH_SHORT).show()

                                        // Loại bỏ câu hỏi vừa trả lời
                                        val nextList = remainingQuestions.filter { it.id != currentQuestion!!.id }
                                        remainingQuestions = nextList

                                        if (nextList.isNotEmpty()) {
                                            currentQuestion = nextList.random()
                                            answer = ""
                                        } else {
                                            isFinished = true
                                        }
                                    } else {
                                        Toast.makeText(context, "Thử lại nhé!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00BAFF))
                        ) {
                            Text("Kiểm tra", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}