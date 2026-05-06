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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

    // 👉 Card đang được chọn (để hiện nút xoá)
    var selectedCardId by remember { mutableStateOf<Int?>(null) }

    // Dialog thêm
    var showAddDialog by remember { mutableStateOf(false) }
    var cardName by remember { mutableStateOf("") }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }

    // Dialog xoá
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
                    Text("Quản lý ảnh", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        val intent = Intent(context, MemoryGameActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF00BAFF)
                )
            )
        }
    ) { padding ->

        // 👉 Click ra ngoài để tắt chọn
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFADECFF))
                .clickable { selectedCardId = null }
        ) {

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(cards
                ) { card ->

                    Card(
                        modifier = Modifier
                            .padding(4.dp)
                            .clickable {
                                selectedCardId =
                                    if (selectedCardId == card.id) null else card.id
                            }
                    ) {

                        Box {
                            AsyncImage(
                                model = card.imageUrl,
                                contentDescription = null,
                                modifier = Modifier.size(110.dp)
                            )

                            // 👉 HIỆN NÚT XOÁ KHI CLICK
                            if (selectedCardId == card.id) {
                                IconButton(
                                    onClick = {
                                        selectedImageToDelete = card
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .background(
                                            Color.Black.copy(0.5f),
                                            shape = CircleShape
                                        )
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // --- DIALOG XOÁ ---
        if (selectedImageToDelete != null) {
            AlertDialog(
                onDismissRequest = { selectedImageToDelete = null },
                title = { Text("Xác nhận") },
                text = {
                    Text("Bạn có chắc muốn xoá '${selectedImageToDelete?.cardName}' không?")
                },
                confirmButton = {
                    TextButton(onClick = {
                        memoryViewModel.deleteCard(selectedImageToDelete!!.id)
                        Toast.makeText(context, "Đã xoá!", Toast.LENGTH_SHORT).show()
                        selectedImageToDelete = null
                    }) {
                        Text("Xoá", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        selectedImageToDelete = null
                    }) {
                        Text("Huỷ")
                    }
                }
            )
        }

        // --- DIALOG THÊM ---
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Thêm ảnh") },
                text = {
                    Column {
                        Button(onClick = {
                            launcher.launch("image/*")
                        }) {
                            Text(if (selectedUri == null) "Chọn ảnh" else "Đã chọn ✅")
                        }

                        OutlinedTextField(
                            value = cardName,
                            onValueChange = { cardName = it },
                            label = { Text("Tên thẻ") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (selectedUri != null && cardName.isNotBlank()) {
                            memoryViewModel.uploadAndSaveCard(
                                selectedUri!!,
                                cardName
                            )
                        }
                    }) {
                        Text("Lưu")
                    }
                }
            )
        }
    }
}