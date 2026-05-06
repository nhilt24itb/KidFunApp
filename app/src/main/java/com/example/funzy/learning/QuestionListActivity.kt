package com.example.funzy.learning

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.funzy.R
import com.example.funzy.model.CountingQuestion
import com.example.funzy.viewmodel.CountingViewModel

class QuestionListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuestionListScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionListScreen(adminViewModel: CountingViewModel = viewModel()) {
    val context = LocalContext.current
    val questions by adminViewModel.questions.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var questionText by remember { mutableStateOf("") }
    var answerText by remember { mutableStateOf("") }

    val lifecycleOwner = LocalLifecycleOwner.current

    val errorMessage by adminViewModel.error.collectAsState()

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
    }


    // 1. Tự động làm mới khi quay lại màn hình
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                adminViewModel.fetchQuestions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 2. Lắng nghe thông báo thành công từ ViewModel
    LaunchedEffect(Unit) {
        adminViewModel.operationSuccess.collect { success ->
            if (success) {
                Toast.makeText(context, "Thành công!", Toast.LENGTH_SHORT).show()
                showAddDialog = false // Đóng dialog khi thêm thành công
                // Reset form
                selectedImageUri = null
                questionText = ""
                answerText = ""
            }
        }
    }

    // 3. Xử lý hiển thị lỗi
    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            adminViewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản lý câu hỏi (Admin)", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { (context as? Activity)?.finish() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF00BAFF))
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = Color(0xFF00BAFF)) {
                Icon(Icons.Default.Add, "Add", tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFADECFF))) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(questions) { question ->
                        QuestionAdminItem(
                            question = question,
                            onDelete = { adminViewModel.deleteQuestion(question.id) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Thêm câu hỏi mới") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { pickImage.launch("image/*") }) {
                            Text(if (selectedImageUri == null) "Chọn ảnh" else "Đã chọn ảnh ✅")
                        }
                        TextField(value = questionText, onValueChange = { questionText = it }, label = { Text("Câu hỏi") })
                        TextField(value = answerText, onValueChange = { answerText = it }, label = { Text("Đáp án") })
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (selectedImageUri != null && questionText.isNotBlank()) {
                            adminViewModel.uploadAndSave(selectedImageUri!!, questionText, answerText, context)
                            showAddDialog = false
                            selectedImageUri = null
                            questionText = ""
                            answerText = ""
                        }
                    }) { Text("Lưu") }
                }
            )
        }
    }
}

@Composable
fun QuestionAdminItem(question: CountingQuestion, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = question.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                placeholder = painterResource(R.drawable.docsach)
            )
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(question.question, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Đáp án: ${question.answer}", color = Color.Gray, fontSize = 14.sp)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
            }
        }
    }
}