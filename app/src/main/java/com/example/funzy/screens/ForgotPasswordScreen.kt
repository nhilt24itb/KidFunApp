package com.example.funzy.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.funzy.R
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.AuthViewModel
import com.example.funzy.viewmodel.AuthViewModelFactory
import com.example.kidfun.ui.theme.DarkBlue
import com.example.kidfun.ui.theme.KidFunTheme
import com.example.kidfun.ui.theme.PrimaryBlue

class ForgotPasswordScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KidFunTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager.getInstance(context) }
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(sessionManager)
                )
                ForgotPasswordContent(
                    authViewModel = authViewModel,
                    onBackClick = { finish() },
                    onOtpSent = { email ->
                        // Chuyển sang màn nhập OTP + mật khẩu mới
                        val intent = Intent(this@ForgotPasswordScreen, ResetPasswordScreen::class.java)
                        intent.putExtra("email", email)
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordContent(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onOtpSent: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }

    val isLoading by authViewModel.isLoading.collectAsState()
    val forgotMessage by authViewModel.forgotMessage.collectAsState()
    val error by authViewModel.error.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(forgotMessage) {
        forgotMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            authViewModel.clearForgotMessage()
            onOtpSent(email) // Chuyển sang màn nhập OTP
        }
    }

    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            authViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlue),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo KidFun",
            modifier = Modifier.size(180.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(15.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Quên mật khẩu?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue
                )

                Text(
                    text = "Nhập email của bạn để nhận mã OTP 6 số",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )

                Button(
                    onClick = { authViewModel.forgotPassword(email) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text("Gửi mã OTP", color = Color.White)
                    }
                }

                TextButton(onClick = onBackClick, enabled = !isLoading) {
                    Text("← Quay lại đăng nhập", fontSize = 14.sp, color = PrimaryBlue)
                }
            }
        }
    }
}