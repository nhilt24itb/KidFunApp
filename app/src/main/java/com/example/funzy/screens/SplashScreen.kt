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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.funzy.MainActivity
import com.example.funzy.R
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.AuthViewModel
import com.example.funzy.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.delay

class SplashScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val sessionManager = remember { SessionManager.getInstance(context) }

            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModelFactory(sessionManager)
            )

            SplashContent()

            LaunchedEffect(Unit) {
                delay(2000)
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

@Composable
fun SplashContent() {
    val infiniteTransition = rememberInfiniteTransition()

    // Scale animation cho logo
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Alpha animation cho text
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4A90E2), Color(0xFF5C6BC0))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo với hiệu ứng scale
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "FunZy Logo",
                modifier = Modifier
                    .size(220.dp)
                    .scale(scale)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Text "FunZy" với hiệu ứng alpha
            Text(
                text = "FunZy",
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(alpha)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Slogan
            Text(
                text = "✨ Học mà chơi - Chơi mà học ✨",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.alpha(alpha)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Loading dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(alpha)
            ) {
                for (i in 1..3) {
                    val dotDelay = i * 200
                    val dotAlpha by rememberInfiniteTransition().animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = dotDelay, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        )
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.White.copy(alpha = dotAlpha), shape = androidx.compose.foundation.shape.CircleShape)
                    )
                }
            }
        }
    }
}