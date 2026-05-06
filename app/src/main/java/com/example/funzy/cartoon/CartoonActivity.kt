package com.example.funzy.cartoon

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.example.funzy.model.CartoonVideo
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.CartoonViewModel

class CartoonActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            android.widget.Toast.makeText(
                this,
                "Cần cấp quyền Camera và Micro để xem video",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkAndRequestPermissions()
        setContent {
            CartoonScreen(onBack = { finish() })
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )

        val needRequest = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needRequest) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartoonScreen(onBack: () -> Unit, cartoonViewModel: CartoonViewModel = viewModel()) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val isAdmin = remember { sessionManager.isAdmin() }

    val videos by cartoonViewModel.videos.collectAsState()
    val isLoading by cartoonViewModel.isLoading.collectAsState()
    var selectedVideo by rememberSaveable { mutableStateOf<CartoonVideo?>(null) }

    var showAddDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var youtubeIdInput by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        cartoonViewModel.fetchCartoonVideos()
    }

    Scaffold(
        topBar = {
            if (selectedVideo == null) {
                TopAppBar(
                    title = {
                        Text(
                            "Phim Hoạt Hình",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        if (isAdmin) {
                            IconButton(onClick = { showAddDialog = true }) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Thêm video",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF00BAFF))
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()
            .let {
                if (selectedVideo == null) it.padding(padding)
                else it
            }
            .background(Color(0xFFE6F3FF))
            ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF00BAFF))
                }
                selectedVideo != null -> {
                    VideoPlayerView(video = selectedVideo!!, onClose = { selectedVideo = null })
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(videos) { video ->
                            VideoCard(
                                video = video,
                                onClick = { selectedVideo = video },
                                onDelete = { cartoonViewModel.deleteVideo(video.id)})
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Thêm Video YouTube Mới") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Tiêu đề phim") }
                        )
                        OutlinedTextField(
                            value = youtubeIdInput,
                            onValueChange = { youtubeIdInput = it },
                            label = { Text("YouTube Video ID") },
                            placeholder = { Text("Ví dụ: dQw4w9WgXcQ") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (titleInput.isNotBlank() && youtubeIdInput.isNotBlank()) {
                            cartoonViewModel.addVideo(titleInput, youtubeIdInput)
                            focusManager.clearFocus()
                            showAddDialog = false
                            titleInput = ""
                            youtubeIdInput = ""
                        }
                    }) { Text("Lưu") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) { Text("Hủy") }
                }
            )
        }
    }

}

@Composable
fun VideoPlayerView(video: CartoonVideo, onClose: () -> Unit) {
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(video.videoUrl)))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        IconButton(onClick = onClose, modifier = Modifier.padding(8.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
        }

        AndroidView(
            factory = {
                androidx.media3.ui.PlayerView(it).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )

        Text(
            text = video.title,
            color = Color.White,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleLarge
        )
    }
}