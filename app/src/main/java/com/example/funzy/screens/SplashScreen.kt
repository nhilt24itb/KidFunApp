package com.example.funzy.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.funzy.MainActivity
import com.example.funzy.R
import com.example.funzy.utils.SessionManager
import com.example.kidfun.ui.theme.KidFunTheme
import com.example.kidfun.ui.theme.PrimaryBlue
import com.example.funzy.viewmodel.AuthViewModel
import com.example.funzy.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.delay

class SplashScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KidFunTheme {
                // --- PHẦN THÊM VÀO/SỬA ĐỔI ---
                val context = LocalContext.current
                val sessionManager = remember { SessionManager.getInstance(context) }

                // Khởi tạo AuthViewModel thông qua Factory
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(sessionManager)
                )
                // -----------------------------

                // Hiển thị giao diện Splash
                SplashContent()

                // Logic chuyển màn hình
                LaunchedEffect(Unit) {
                    delay(2000)
                    // Kiểm tra trạng thái đăng nhập từ StateFlow của ViewModel
                    if (authViewModel.isLoggedIn.value) {
                        startActivity(Intent(this@SplashScreen, MainActivity::class.java))
                    } else {
                        startActivity(Intent(this@SplashScreen, LoginScreen::class.java))
                    }
                    finish()
                }
            }
        }
    }
}

@Composable
fun SplashContent() {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlue),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "KidFun Logo",
                modifier = Modifier
                    .size(250.dp)
                    .scale(scale)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "KidFun",
                color = androidx.compose.ui.graphics.Color.White,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
            )
        }
    }
}