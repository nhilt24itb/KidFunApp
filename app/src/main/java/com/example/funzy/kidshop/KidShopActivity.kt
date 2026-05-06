package com.example.funzy.kidshop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.funzy.MainActivity
import com.example.funzy.viewmodel.KidShopViewModel
import com.example.kidfun.ui.theme.BackgroundColor
import com.example.kidfun.ui.theme.PrimaryColor
import com.example.kidfun.ui.theme.TextPrimary
import com.example.kidfun.ui.theme.TextSecondary

class KidShopActivity : ComponentActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {  }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KidShopScreen(viewModel: KidShopViewModel){
    val parentName by viewModel.parentName.collectAsState()
    val context= LocalContext.current
    val isAdmin by viewModel.isAdmin.collectAsState()



    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Xin chào", fontSize = 14.sp,  color = TextSecondary)
                        Text(parentName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                actions = {
                    IconButton(onClick ={
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Trở về",
                            tint= PrimaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = {BottomNavigationBar(isAdmin= isAdmin)}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundColor)
                .verticalScroll(rememberScrollState())
        ) { }
    }
    ]}
}