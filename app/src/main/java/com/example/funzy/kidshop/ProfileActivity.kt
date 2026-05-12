package com.example.funzy.kidshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.funzy.repository.ProfileKidShopRepository
import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.ProfileUserViewModel
import com.example.funzy.viewmodel.ProfileViewModel

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager.getInstance(this)

        setContent {
            val viewModel = remember {
                ProfileViewModel(sessionManager)
            }

            ProfileScreen(
                onBack = { finish() },
                viewModel = viewModel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel
) {
    var showForm by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var editingAddressId by remember { mutableStateOf<Int?>(null) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val context = LocalContext.current
    var addressToDelete by remember { mutableStateOf<Int?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val sessionManager = remember { SessionManager.getInstance(context) }
    val userId = sessionManager.getUserId()

    val addresses by viewModel.addresses.collectAsState()
    val profileUserViewModel: ProfileUserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ProfileKidShopRepository(RetrofitInstance.api)
                @Suppress("UNCHECKED_CAST")
                return ProfileUserViewModel(sessionManager, repository) as T
            }
        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, userId) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.fetchAddresses()
            profileUserViewModel.fetchUserProfile(userId)
        }
    }

    val userProfile by profileUserViewModel.userProfile.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("👤 ", fontSize = 20.sp, color = Color.White)
                        Text(
                            text = "FunZy",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Text(" | Cá nhân", fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF4A90E2)),
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Trở về",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(userProfile?.avatarUrl ?: ""),
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .shadow(4.dp, CircleShape)
                            .background(Color(0xFFE0E0E0), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            userProfile?.parentName ?: "Phụ huynh",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50)
                        )
                        Text(
                            "👶 ${userProfile?.childName ?: "Bé yêu"}",
                            fontSize = 14.sp,
                            color = Color(0xFF7F8C8D)
                        )
                        if (userProfile?.age != null && userProfile?.age!! > 0) {
                            Text(
                                "🎂 ${userProfile?.age} tuổi",
                                fontSize = 13.sp,
                                color = Color(0xFF4A90E2)
                            )
                        }
                    }
                }
            }

            // Address Management Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "📦 Địa chỉ của tôi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50)
                )
                Button(
                    onClick = {
                        if (showForm && isEditing) {
                            showForm = false
                            isEditing = false
                            editingAddressId = null
                            fullName = ""
                            phone = ""
                            location = ""
                        } else {
                            showForm = !showForm
                            isEditing = false
                            editingAddressId = null
                            fullName = ""
                            phone = ""
                            location = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (showForm) "Đóng" else "Thêm mới",
                        fontSize = 13.sp
                    )
                }
            }

            // Add/Edit Address Form
            if (showForm) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("👤 Họ tên người nhận") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4A90E2),
                                focusedLabelColor = Color(0xFF4A90E2)
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("📞 Số điện thoại") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4A90E2),
                                focusedLabelColor = Color(0xFF4A90E2)
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("📍 Địa chỉ chi tiết") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF4A90E2),
                                focusedLabelColor = Color(0xFF4A90E2)
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    showForm = false
                                    isEditing = false
                                    editingAddressId = null
                                    fullName = ""
                                    phone = ""
                                    location = ""
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Hủy", color = Color(0xFF7F8C8D))
                            }

                            Button(
                                onClick = {
                                    if (fullName.isNotBlank() && phone.isNotBlank() && location.isNotBlank()) {
                                        if (isEditing && editingAddressId != null) {
                                            viewModel.updateAddress(editingAddressId!!, fullName, phone, location)
                                        } else {
                                            viewModel.addAddress(fullName, phone, location)
                                        }
                                        fullName = ""
                                        phone = ""
                                        location = ""
                                        showForm = false
                                        isEditing = false
                                        editingAddressId = null
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A90E2)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isEditing) "Cập nhật" else "Lưu", color = Color.White)
                            }
                        }
                    }
                }
            }

            // Address List
            if (addresses.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = Color(0xFFB0BEC5)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Chưa có địa chỉ nào",
                                color = Color(0xFF90A4AE),
                                fontSize = 14.sp
                            )
                            Text(
                                "Nhấn 'Thêm mới' để tạo địa chỉ",
                                color = Color(0xFFB0BEC5),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                addresses.forEach { addr ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                fullName = addr.fullName
                                phone = addr.phoneNumber
                                location = addr.location
                                editingAddressId = addr.id
                                isEditing = true
                                showForm = true
                            }
                            .shadow(2.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        addr.fullName,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF2C3E50)
                                    )
                                    if (addr.isDefault) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFF4CAF50).copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                "Mặc định",
                                                fontSize = 10.sp,
                                                color = Color(0xFF4CAF50),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    "📞 ${addr.phoneNumber}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF7F8C8D)
                                )
                                Text(
                                    "📍 ${addr.location}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF7F8C8D)
                                )
                            }

                            Row {
                                if (!addr.isDefault) {
                                    IconButton(onClick = {
                                        viewModel.setDefaultAddress(addr.id)
                                    }) {
                                        Icon(
                                            Icons.Outlined.RadioButtonUnchecked,
                                            contentDescription = "Đặt mặc định",
                                            tint = Color(0xFF90A4AE),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                IconButton(onClick = {
                                    addressToDelete = addr.id
                                    showDeleteDialog = true
                                }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Xoá",
                                        tint = Color(0xFFE57373),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && addressToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    "🗑️ Xác nhận xoá",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C3E50)
                )
            },
            text = { Text("Bạn có chắc muốn xoá địa chỉ này không?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAddress(addressToDelete!!.toInt())
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Xoá", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Hủy", color = Color(0xFF90A4AE))
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}