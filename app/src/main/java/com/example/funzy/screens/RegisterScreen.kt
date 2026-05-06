package com.example.funzy.screens

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.funzy.R
import com.example.funzy.utils.SessionManager
import com.example.kidfun.ui.theme.*
import com.example.funzy.viewmodel.AuthViewModel
import com.example.funzy.viewmodel.AuthViewModelFactory
import java.util.Calendar

class RegisterScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            KidFunTheme {
                // 1. Lấy context và khởi tạo SessionManager
                val context = LocalContext.current
                val sessionManager = remember { SessionManager.getInstance(context) }

                // 2. Khởi tạo AuthViewModel thông qua Factory
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(sessionManager)
                )

                RegisterContent(
                    authViewModel = authViewModel, // Truyền trực tiếp vào đây
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContent(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var childName by remember { mutableStateOf("") }
    var birthYear by remember { mutableStateOf(2020) }
    var passwordVisible by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val isLoading by authViewModel.isLoading.collectAsState()
    val registerMessage by authViewModel.registerMessage.collectAsState()
    val error by authViewModel.error.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = (2005..currentYear).toList()
    val age = currentYear - birthYear

    // Xử lý kết quả register
    LaunchedEffect(registerMessage, error) {
        registerMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            authViewModel.clearRegisterMessage()
            onBackClick() // Quay lại màn hình login
        }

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
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo KidFun",
            modifier = Modifier.size(150.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(15.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Đăng ký",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Mật khẩu") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            enabled = !isLoading
                        ) {
                            Text(if (passwordVisible) "Ẩn" else "Hiện", fontSize = 12.sp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Tên phụ huynh") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )

                OutlinedTextField(
                    value = childName,
                    onValueChange = { childName = it },
                    label = { Text("Tên bé") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = birthYear.toString(),
                        onValueChange = {},
                        label = { Text("Năm sinh của bé") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        enabled = !isLoading
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        years.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    birthYear = year
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Tuổi của bé: $age tuổi",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Button(
                    onClick = {
                        authViewModel.register(email, password, parentName, childName, birthYear)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text("Đăng ký", color = Color.White)
                    }
                }

                TextButton(
                    onClick = onBackClick,
                    enabled = !isLoading
                ) {
                    Text(
                        "← Đã có tài khoản? Đăng nhập",
                        fontSize = 14.sp,
                        color = PrimaryBlue
                    )
                }
            }
        }
    }
}