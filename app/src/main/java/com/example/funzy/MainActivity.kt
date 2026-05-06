package com.example.funzy

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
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
import coil.compose.rememberAsyncImagePainter
import com.example.funzy.R
import com.example.funzy.cartoon.CartoonActivity
import com.example.funzy.learning.LearningGameActivity
import com.example.funzy.ui.screens.LoginScreen
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.AuthViewModel
import com.example.funzy.viewmodel.AuthViewModelFactory
import com.example.kidfun.ui.theme.BackgroundBlue
import com.example.kidfun.ui.theme.DarkBlue
import com.example.kidfun.ui.theme.KidFunTheme
import com.example.kidfun.ui.theme.PrimaryBlue


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            KidFunTheme {
                MainContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent() {


    val context = LocalContext.current
    // 1. Lấy sessionManager
    val sessionManager = remember { SessionManager.getInstance(context) }

    // 2. Truyền Factory vào hàm viewModel()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(sessionManager = sessionManager)
    )
    val currentUser by authViewModel.currentUser.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo2),
                            contentDescription = "KidFun Logo",
                            modifier = Modifier.height(50.dp)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        Toast.makeText(context, "Đã đăng xuất", Toast.LENGTH_SHORT).show()
                        context.startActivity(Intent(context, LoginScreen::class.java))
                        (context as? ComponentActivity)?.finish()
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                            contentDescription = "Đăng xuất",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundBlue)
        ) {
            // Profile Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = if (!currentUser?.avatarUrl.isNullOrEmpty()) {
                        rememberAsyncImagePainter(currentUser!!.avatarUrl)
                    } else {
                        painterResource(id = R.drawable.avt)
                    },
                    contentDescription = "User Avatar",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Chào bé ${currentUser?.childName ?: "Bé yêu"} 💋",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue
                )

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFF9800)
                    ) {
                        Text(
                            text = "👑 ADMIN",
                            fontSize = 12.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Content Grid
            val categories = listOf(
                Triple(R.drawable.hoctap, "Học Tập") {
                    context.startActivity(Intent(context, LearningGameActivity::class.java))
                },
                Triple(R.drawable.hoathinh, "Hoạt hình") {
                    context.startActivity(Intent(context, CartoonActivity::class.java))
                },
                Triple(R.drawable.kidshop, "Kid Shop") {
                    context.startActivity(Intent(context, KidShopActivity::class.java))
                },
                Triple(R.drawable.thongtin, "Cá nhân") {
                    //context.startActivity(Intent(context, PersonalInfoActivity::class.java))
                },
                Triple(R.drawable.kidbot, "Chat với AI") {
                    //context.startActivity(Intent(context, ChatbotActivity::class.java))
                }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                categories.chunked(2).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowItems.forEach { (icon, label, onClick) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onClick() }
                            ) {
                                Image(
                                    painter = painterResource(id = icon),
                                    contentDescription = label,
                                    modifier = Modifier
                                        .size(180.dp)
                                        .background(Color(0xFF0092E1), shape = RoundedCornerShape(16.dp))
                                        .padding(8.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = label,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkBlue
                                )
                            }
                        }
                        // Nếu số lượng item lẻ, thêm spacer
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}