package com.example.funzy.kidshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.funzy.model.CartItem
import com.example.funzy.model.Rating
import com.example.funzy.repository.ProfileKidShopRepository
import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.ProfileUserViewModel
import com.example.funzy.viewmodel.RatingStatus
import com.example.funzy.viewmodel.RatingViewModel
import com.example.kidfun.ui.theme.BackgroundColor
import com.example.kidfun.ui.theme.CardColor
import com.example.kidfun.ui.theme.PrimaryColor
import com.example.kidfun.ui.theme.TextPrimary
import kotlinx.coroutines.launch

class RatingActivity : ComponentActivity() {

    private val ratingViewModel: RatingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val productId = intent.getIntExtra("productId", 0)
        val productName = intent.getStringExtra("productName") ?: ""
        val productPrice = intent.getIntExtra("productPrice", 0)
        val productImageUrl = intent.getStringExtra("productImageUrl") ?: ""
        val productQuantity = intent.getIntExtra("productQuantity", 1)
        val orderId = intent.getIntExtra("orderId", 0)
        val userId = intent.getIntExtra("userId", 0)

        val sessionManager = SessionManager.getInstance(this)
        val currentUser = sessionManager.getUser()

        if (productId == 0 || currentUser == null) {
            finish()
            return
        }

        val cartItem = CartItem(
            productId = productId,
            name = productName,
            price = productPrice,
            imageUrl = productImageUrl,
            quantity = productQuantity
        )

        setContent {
            RatingScreen(
                cartItem = cartItem,
                orderId = orderId,
                userId = currentUser.id,
                ratingViewModel = ratingViewModel,
                onBack = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingScreen(
    cartItem: CartItem,
    orderId: Int,
    userId: Int,
    ratingViewModel: RatingViewModel,
    onBack: () -> Unit
) {
    var existingRating by remember { mutableStateOf<Rating?>(null) }
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }


    val context       = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val userId        = sessionManager.getUserId()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val ratingStatus by ratingViewModel.ratingStatus.collectAsState()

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

    LaunchedEffect(userId, cartItem.productId, orderId) {
        ratingViewModel.getRatingByUser(
            userId = userId,
            productId = cartItem.productId,
            orderId = orderId
        ) { ratingFromDb ->
            if (ratingFromDb != null) {
                existingRating = ratingFromDb
                rating = ratingFromDb.rating
                comment = ratingFromDb.comment
            }
        }
    }

    LaunchedEffect(ratingStatus) {
        when (ratingStatus) {
            is RatingStatus.Success -> {
                snackbarHostState.showSnackbar(
                    if (existingRating == null) "Đánh giá thành công!"
                    else "Cập nhật đánh giá thành công!"
                )
                onBack()
            }
            is RatingStatus.Error -> {
                snackbarHostState.showSnackbar(
                    (ratingStatus as RatingStatus.Error).message
                )
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingRating == null) "Đánh giá sản phẩm"
                        else "Chỉnh sửa đánh giá",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundColor
                )
            )
        },
        containerColor = BackgroundColor
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProductInfoCard(cartItem)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Đánh giá của bạn",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            RatingStars(
                currentRating = rating,
                onRatingChanged = { rating = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                label = { Text("Nhận xét của bạn") },
                placeholder = { Text("Hãy chia sẻ trải nghiệm của bạn...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryColor,
                    focusedLabelColor = PrimaryColor
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {

                    if (rating == 0) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Vui lòng chọn số sao!")
                        }
                        return@Button
                    }

                    val userName = userProfile?.parentName ?: "Người dùng"

                    val ratingToSend = Rating(
                        id = existingRating?.id ?: 0,
                        productId = cartItem.productId,
                        userId = userId,
                        orderId = orderId,
                        rating = rating,
                        comment = comment.trim(),
                        date = "",
                        userName = userName
                    )

                    if (existingRating == null) {
                        ratingViewModel.submitRating(ratingToSend)
                    } else {
                        ratingViewModel.updateRating(ratingToSend)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                if (ratingStatus is RatingStatus.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = if (existingRating == null) "Gửi đánh giá"
                        else "Cập nhật đánh giá",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ProductInfoCard(cartItem: CartItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = cartItem.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = cartItem.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatPrice(cartItem.price)} VNĐ",
                    color = Color.Red,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun RatingStars(
    currentRating: Int,
    onRatingChanged: (Int) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= currentRating) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = if (i <= currentRating) Color(0xFFFFB800) else Color.Gray,
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onRatingChanged(i) }
            )
        }
    }
}