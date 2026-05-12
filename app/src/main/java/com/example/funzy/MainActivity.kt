package com.example.funzy

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import com.example.funzy.ChatBot.ChatbotActivity
import com.example.funzy.cartoon.CartoonActivity
import com.example.funzy.kidshop.KidShopActivity
import com.example.funzy.learning.LearningGameActivity
import com.example.funzy.ui.screens.LoginScreen
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.AuthViewModel
import com.example.funzy.viewmodel.AuthViewModelFactory
import com.example.funzy.personal.PersonalInfoActivity
import com.example.funzy.repository.ProfileKidShopRepository
import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.viewmodel.ProfileUserViewModel
import com.example.kidfun.ui.theme.KidFunTheme

// ── Màu sắc giao diện mới ──────────────────────────────────────────────────────────
private val TopGradientStart   = Color(0xFF4A90E2)
private val TopGradientEnd     = Color(0xFF5C6BC0)
private val BackgroundLight    = Color(0xFFF5F7FF)
private val CardBackground     = Color(0xFFFFFFFF)
private val TextPrimary        = Color(0xFF2C3E50)
private val TextSecondary      = Color(0xFF7F8C8D)
private val AdminOrange        = Color(0xFFFF9800)

// Màu pastel tươi sáng cho từng card menu
private val CardColors = listOf(
    Color(0xFFFFE0E0), // Học Tập   – hồng nhạt
    Color(0xFFE8EAF6), // Hoạt hình – tím nhạt
    Color(0xFFE0F2E9), // Kid Shop  – xanh lá nhạt
    Color(0xFFFFF3E0), // Cá nhân   – cam nhạt
    Color(0xFFE0F2F1)  // Chat AI   – xanh mint
)

private val IconBgColors = listOf(
    Color(0xFFE57373),
    Color(0xFF7986CB),
    Color(0xFF81C784),
    Color(0xFFFFB74D),
    Color(0xFF4DB6AC)
)

// ──────────────────────────────────────────────────────────────────────────────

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
    val context       = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val userId        = sessionManager.getUserId()

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(sessionManager = sessionManager)
    )
    val isAdmin by authViewModel.isAdmin.collectAsState()

    val profileViewModel: ProfileUserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ProfileKidShopRepository(RetrofitInstance.api)
                @Suppress("UNCHECKED_CAST")
                return ProfileUserViewModel(sessionManager, repository) as T
            }
        }
    )
    val userProfile by profileViewModel.userProfile.collectAsState()
    LaunchedEffect(userId) { profileViewModel.fetchUserProfile(userId) }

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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.background(
                    Brush.horizontalGradient(
                        colors = listOf(TopGradientStart, TopGradientEnd)
                    )
                )
            )
        },
        containerColor = BackgroundLight
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Header gradient ──────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(TopGradientEnd, BackgroundLight),
                            startY = 0f,
                            endY = 300f
                        )
                    )
            ) {
                ProfileHeader(
                    childName  = userProfile?.childName,
                    avatarUrl  = userProfile?.avatarUrl,
                    isAdmin    = isAdmin
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Grid menu ────────────────────────────────────────────────────
            val categories = listOf(
                MenuItemData(R.drawable.hoctap,  "Học Tập",    0) {
                    context.startActivity(Intent(context, LearningGameActivity::class.java))
                },
                MenuItemData(R.drawable.hoathinh, "Hoạt hình", 1) {
                    context.startActivity(Intent(context, CartoonActivity::class.java))
                },
                MenuItemData(R.drawable.kidshop, "Kid Shop",  2) {
                    context.startActivity(Intent(context, KidShopActivity::class.java))
                },
                MenuItemData(R.drawable.thongtin, "Cá nhân",   3) {
                    context.startActivity(Intent(context, PersonalInfoActivity::class.java))
                }
            )

            val chatItem = MenuItemData(R.drawable.kidbot, "Chat với AI", 4) {
                context.startActivity(Intent(context, ChatbotActivity::class.java))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2×2 grid
                categories.chunked(2).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEach { item ->
                            MenuCard(
                                item    = item,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Fill empty space if needed
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Chat AI – full width
                ChatAiCard(item = chatItem)

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

// ── Data class ────────────────────────────────────────────────────────
private data class MenuItemData(
    val icon    : Int,
    val label   : String,
    val colorIdx: Int,
    val onClick : () -> Unit
)

// ── Profile header ────────────────────────────────────────────────────────────
@Composable
private fun ProfileHeader(
    childName : String?,
    avatarUrl : String?,
    isAdmin   : Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar với viền trắng + shadow
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(110.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            Image(
                painter = if (!avatarUrl.isNullOrEmpty())
                    rememberAsyncImagePainter(avatarUrl)
                else
                    painterResource(id = R.drawable.avt),
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            // Decorative ring
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "✨ Chào bé ${childName ?: "Bé yêu"} ✨",
            fontSize   = 22.sp,
            fontWeight = FontWeight.Bold,
            color      = TextPrimary,
            textAlign  = TextAlign.Center
        )

        if (isAdmin) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AdminOrange,
                modifier = Modifier.shadow(4.dp, RoundedCornerShape(24.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text("👑", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ADMIN",
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ── Menu card (2×2) ───────────────────────────────────────────────────────────
@Composable
private fun MenuCard(
    item    : MenuItemData,
    modifier: Modifier = Modifier
) {
    val cardColor   = CardColors[item.colorIdx]
    val iconBgColor = IconBgColors[item.colorIdx]

    Card(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(8.dp, RoundedCornerShape(28.dp))
            .clickable { item.onClick() },
        shape  = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon container tròn với hiệu ứng gradient nhẹ
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                iconBgColor.copy(alpha = 0.3f),
                                iconBgColor.copy(alpha = 0.15f)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = iconBgColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                Image(
                    painter            = painterResource(id = item.icon),
                    contentDescription = item.label,
                    modifier           = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text       = item.label,
                fontSize   = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color      = TextPrimary,
                textAlign  = TextAlign.Center
            )
        }
    }
}

// ── Chat AI card – full width với style đặc biệt ─────────────────────────────────
@Composable
private fun ChatAiCard(item: MenuItemData) {
    val cardColor   = CardColors[item.colorIdx]
    val iconBgColor = IconBgColors[item.colorIdx]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp))
            .clickable { item.onClick() },
        shape  = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment   = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Icon container
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                iconBgColor.copy(alpha = 0.3f),
                                iconBgColor.copy(alpha = 0.15f)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = iconBgColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Image(
                    painter            = painterResource(id = item.icon),
                    contentDescription = item.label,
                    modifier           = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text       = item.label,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextPrimary
                )
                Text(
                    text       = "Hỏi tôi bất cứ điều gì! 💬",
                    fontSize   = 13.sp,
                    color      = TextSecondary
                )
            }
        }
    }
}