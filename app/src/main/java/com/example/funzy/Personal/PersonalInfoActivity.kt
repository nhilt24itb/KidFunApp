package com.example.funzy.personal

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.example.funzy.R
import com.example.funzy.repository.ProfileKidShopRepository
import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.repository.UpdateProfileRequest
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.ProfileUserViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.Calendar

class PersonalInfoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PersonalInfoScreen()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PersonalInfoScreen() {
        val context = LocalContext.current
        val sessionManager = remember { SessionManager.getInstance(context) }
        val userId = sessionManager.getUserId()

        val profileViewModel: ProfileUserViewModel = viewModel(
            factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = ProfileKidShopRepository(RetrofitInstance.api)
                    @Suppress("UNCHECKED_CAST")
                    return ProfileUserViewModel(sessionManager, repository) as T
                }
            }
        )

        var parentName by remember { mutableStateOf("") }
        var childName by remember { mutableStateOf("") }
        var birthYear by remember { mutableStateOf(0) }
        var age by remember { mutableStateOf(0) }
        var avatarUrl by remember { mutableStateOf("") }

        var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
        var isEditing by remember { mutableStateOf(false) }

        val isLoading by profileViewModel.isLoading.collectAsState()
        val coroutineScope = rememberCoroutineScope()

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
            onResult = { uri -> selectedImageUri = uri }
        )

        LaunchedEffect(userId) {
            profileViewModel.fetchUserProfile(userId)
        }

        val userProfile by profileViewModel.userProfile.collectAsState()
        LaunchedEffect(userProfile) {
            userProfile?.let {
                parentName = it.parentName
                childName = it.childName
                birthYear = it.birthYear
                age = it.age
                avatarUrl = it.avatarUrl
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
                            Text(" | Cá Nhân", fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF4A90E2))
                )
            },
            containerColor = Color(0xFFF8F9FA)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFE8F4FD), Color(0xFFD1E8F7))
                        )
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Title
                Text(
                    text = "👤 Thông Tin Cá Nhân",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50),
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Cập nhật thông tin của bé và gia đình",
                    fontSize = 14.sp,
                    color = Color(0xFF7F8C8D)
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (isLoading && userProfile == null) {
                    CircularProgressIndicator(
                        color = Color(0xFF4A90E2),
                        modifier = Modifier.size(48.dp)
                    )
                } else {
                    // Avatar Section
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .shadow(16.dp, CircleShape)
                    ) {
                        when {
                            selectedImageUri != null -> {
                                Image(
                                    painter = rememberAsyncImagePainter(selectedImageUri),
                                    contentDescription = "Ảnh mới",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            avatarUrl.isNotEmpty() -> {
                                Image(
                                    painter = rememberAsyncImagePainter(avatarUrl),
                                    contentDescription = "Ảnh đại diện",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFE0E0E0), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "Default Avatar",
                                        modifier = Modifier.size(70.dp),
                                        tint = Color(0xFFB0BEC5)
                                    )
                                }
                            }
                        }

                        // Edit Avatar Button
                        if (isEditing) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(40.dp)
                                    .shadow(8.dp, CircleShape),
                                shape = CircleShape,
                                color = Color(0xFF4A90E2),
                                onClick = { launcher.launch("image/*") }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Chọn ảnh",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isEditing) {
                        // Edit Mode - Form Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    "✏️ Chỉnh sửa thông tin",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2C3E50)
                                )

                                OutlinedTextField(
                                    value = parentName,
                                    onValueChange = { parentName = it },
                                    label = { Text("👨‍👩 Tên phụ huynh") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF4A90E2),
                                        focusedLabelColor = Color(0xFF4A90E2),
                                        cursorColor = Color(0xFF4A90E2)
                                    )
                                )

                                OutlinedTextField(
                                    value = childName,
                                    onValueChange = { childName = it },
                                    label = { Text("👶 Tên bé") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF4A90E2),
                                        focusedLabelColor = Color(0xFF4A90E2),
                                        cursorColor = Color(0xFF4A90E2)
                                    )
                                )

                                OutlinedTextField(
                                    value = if (birthYear > 0) birthYear.toString() else "",
                                    onValueChange = { input ->
                                        val newYear = input.toIntOrNull()
                                        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                                        if (newYear != null && newYear in 1900..currentYear) {
                                            birthYear = newYear
                                            age = currentYear - newYear
                                        }
                                    },
                                    label = { Text("📅 Năm sinh của bé") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF4A90E2),
                                        focusedLabelColor = Color(0xFF4A90E2),
                                        cursorColor = Color(0xFF4A90E2)
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = { isEditing = false },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("Hủy", color = Color(0xFF7F8C8D))
                                    }

                                    Button(
                                        onClick = {
                                            if (parentName.isNotBlank() && childName.isNotBlank()) {
                                                if (selectedImageUri != null) {
                                                    coroutineScope.launch {
                                                        val imageUrl = uploadImageToCloudinary(context, selectedImageUri!!)
                                                        if (imageUrl.isNotEmpty()) {
                                                            avatarUrl = imageUrl
                                                        }
                                                        profileViewModel.updateUserProfile(
                                                            UpdateProfileRequest(
                                                                userId = userId,
                                                                parentName = parentName,
                                                                childName = childName,
                                                                birthYear = birthYear,
                                                                avatarUrl = avatarUrl
                                                            )
                                                        ) { success ->
                                                            if (success) isEditing = false
                                                        }
                                                    }
                                                } else {
                                                    profileViewModel.updateUserProfile(
                                                        UpdateProfileRequest(
                                                            userId = userId,
                                                            parentName = parentName,
                                                            childName = childName,
                                                            birthYear = birthYear,
                                                            avatarUrl = avatarUrl
                                                        )
                                                    ) { success ->
                                                        if (success) isEditing = false
                                                    }
                                                }
                                            } else {
                                                Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("💾 Lưu", color = Color.White)
                                    }
                                }
                            }
                        }
                    } else {
                        // View Mode - Info Cards
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .shadow(8.dp, RoundedCornerShape(28.dp)),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Parent Name
                                InfoCardRow(
                                    icon = "👨‍👩",
                                    label = "Tên phụ huynh",
                                    value = parentName.ifEmpty { "Chưa cập nhật" }
                                )

                                Divider(color = Color(0xFFF0F0F0))

                                // Child Name
                                InfoCardRow(
                                    icon = "👶",
                                    label = "Tên bé",
                                    value = childName.ifEmpty { "Chưa cập nhật" }
                                )

                                Divider(color = Color(0xFFF0F0F0))

                                // Birth Year
                                InfoCardRow(
                                    icon = "📅",
                                    label = "Năm sinh",
                                    value = if (birthYear > 0) birthYear.toString() else "Chưa cập nhật"
                                )

                                Divider(color = Color(0xFFF0F0F0))

                                // Age
                                InfoCardRow(
                                    icon = "🎂",
                                    label = "Tuổi của bé",
                                    value = if (age > 0) "$age tuổi" else "Chưa cập nhật"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Edit Button
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                            shape = RoundedCornerShape(30.dp),
                            elevation = ButtonDefaults.buttonElevation(4.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("✏️ Chỉnh sửa thông tin", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    private suspend fun uploadImageToCloudinary(context: Context, uri: Uri): String {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val file = File.createTempFile("upload", ".jpg", context.cacheDir)
        inputStream?.use { input -> FileOutputStream(file).use { output -> input.copyTo(output) } }

        val cloudinary = Cloudinary(
            mapOf(
                "cloud_name" to "dhkshat4s",
                "api_key" to "681766856968325",
                "api_secret" to "AbNkhf0Pp_067l1KVrsX7jVBJ2s"
            )
        )

        return withContext(Dispatchers.IO) {
            try {
                val result = cloudinary.uploader().upload(file, ObjectUtils.emptyMap())
                result["secure_url"] as? String ?: ""
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
    }

    @Composable
    fun InfoCardRow(
        icon: String,
        label: String,
        value: String
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    label,
                    fontSize = 14.sp,
                    color = Color(0xFF7F8C8D),
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2C3E50),
                textAlign = TextAlign.End
            )
        }
    }
}