package com.example.funzy.learning

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.funzy.model.MemoryCardResponse
import com.example.funzy.viewmodel.MemoryViewModel

class ImageManagerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ImageManagerScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageManagerScreen(memoryViewModel: MemoryViewModel = viewModel()) {
    val context = LocalContext.current
    val cards by memoryViewModel.adminCards.collectAsState()
    val isLoading by memoryViewModel.isLoading.collectAsState()

    var selectedCardId by remember { mutableStateOf<Int?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var cardName by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageToDelete by remember { mutableStateOf<MemoryCardResponse?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) {
        selectedUri = it
        showAddDialog = true
    }

    LaunchedEffect(Unit) {
        memoryViewModel.fetchAdminCards()
    }

    LaunchedEffect(Unit) {
        memoryViewModel.operationSuccess.collect {
            showAddDialog = false
            cardName = ""
            selectedUri = null
            selectedImageToDelete = null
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
                        Text(" | Quản lý Ảnh", fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = Intent(context, MemoryGameActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        launcher.launch("image/*")
                    }) {
                        Icon(Icons.Default.Add, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF4A90E2))
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE8F4FD), Color(0xFFD1E8F7))
                    )
                )
                .clickable { selectedCardId = null }
        ) {
            if (cards.isEmpty() && !isLoading) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🖼️", fontSize = 64.sp)
                    Text(
                        "Chưa có ảnh nào",
                        fontSize = 18.sp,
                        color = Color(0xFF7F8C8D),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Nhấn + để thêm ảnh mới",
                        fontSize = 14.sp,
                        color = Color(0xFFB0BEC5)
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cards) { card ->
                        Card(
                            modifier = Modifier
                                .padding(4.dp)
                                .shadow(8.dp, RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedCardId = if (selectedCardId == card.id) null else card.id
                                },
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(0.dp)
                        ) {
                            Box {
                                AsyncImage(
                                    model = card.imageUrl,
                                    contentDescription = card.cardName,
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                )

                                if (selectedCardId == card.id) {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(32.dp),
                                        shape = CircleShape,
                                        color = Color(0xFFE57373),
                                        onClick = {
                                            selectedImageToDelete = card
                                        }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Xoá",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF4A90E2)
                )
            }
        }

        // Dialog xoá
        if (selectedImageToDelete != null) {
            AlertDialog(
                onDismissRequest = { selectedImageToDelete = null },
                title = { Text("🗑️ Xác nhận xoá", fontWeight = FontWeight.Bold) },
                text = { Text("Bạn có chắc muốn xoá '${selectedImageToDelete?.cardName}' không?") },
                confirmButton = {
                    Button(
                        onClick = {
                            memoryViewModel.deleteCard(selectedImageToDelete!!.id)
                            Toast.makeText(context, "✅ Đã xoá!", Toast.LENGTH_SHORT).show()
                            selectedImageToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Xoá", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedImageToDelete = null }) {
                        Text("Hủy", color = Color(0xFF90A4AE))
                    }
                },
                shape = RoundedCornerShape(20.dp)
            )
        }

        // Dialog thêm
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("➕ Thêm ảnh mới", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { launcher.launch("image/*") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (selectedUri == null) "Chọn ảnh từ thư viện" else "✅ Đã chọn ảnh")
                        }

                        OutlinedTextField(
                            value = cardName,
                            onValueChange = { cardName = it },
                            label = { Text("📝 Tên thẻ") },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4A90E2),
                                focusedLabelColor = Color(0xFF4A90E2)
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (selectedUri != null && cardName.isNotBlank()) {
                                memoryViewModel.uploadAndSaveCard(selectedUri!!, cardName)
                            } else {
                                Toast.makeText(context, "Vui lòng chọn ảnh và nhập tên", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("💾 Lưu")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Hủy", color = Color(0xFF90A4AE))
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}