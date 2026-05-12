package com.example.funzy.kidshop


import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.HorizontalPagerIndicator
import com.google.accompanist.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import coil.compose.rememberImagePainter
import com.example.funzy.MainActivity
import com.example.funzy.viewmodel.KidShopViewModel
import com.example.kidfun.ui.theme.BackgroundColor
import com.example.kidfun.ui.theme.PrimaryColor
import com.example.kidfun.ui.theme.TextPrimary
import com.example.kidfun.ui.theme.TextSecondary
import com.example.funzy.R
import com.example.funzy.model.Category
import com.example.funzy.model.Product
import com.example.funzy.model.Rating
import com.example.funzy.viewmodel.RatingViewModel
import com.example.kidfun.ui.theme.AccentColor
import com.example.kidfun.ui.theme.CardBackground
import java.text.NumberFormat
import java.util.Locale
import kotlin.collections.set
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.repeatOnLifecycle
import com.example.funzy.repository.ProfileKidShopRepository
import com.example.funzy.repository.RetrofitInstance
import com.example.funzy.utils.SessionManager
import com.example.funzy.viewmodel.ProfileUserViewModel

class KidShopActivity : ComponentActivity(){
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KidShopScreen()
        }

    }
    override fun onResume() {
        super.onResume()
        // Không làm gì ở đây vì ViewModel được tạo trong Compose
        // Xem fix trong KidShopScreen bên dưới
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KidShopScreen() {
    val viewModel: KidShopViewModel = viewModel()
    var parentName by remember { mutableStateOf("") }
    val context = LocalContext.current
    val sessionManager = remember { SessionManager.getInstance(context) }
    val userId = sessionManager.getUserId()
    val isAdmin = remember { sessionManager.isAdmin() }
    val categories by viewModel.categories.collectAsState()
    val allRecommendedProducts by viewModel.recommendedProducts.collectAsState()
    val ratingViewModel: RatingViewModel = viewModel()
    val ratingsMap = remember { mutableStateMapOf<Int, List<Rating>>() }
    val isLoading by viewModel.isLoading.collectAsState()



    val profileViewModel: ProfileUserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ProfileKidShopRepository(RetrofitInstance.api)
                @Suppress("UNCHECKED_CAST")
                return ProfileUserViewModel(sessionManager, repository) as T
            }
        }
    )



    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, userId) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {

            viewModel.fetchProduct()
            profileViewModel.fetchUserProfile(userId)

            allRecommendedProducts.forEach { product ->
                ratingViewModel.getRatingByProduct(product.id) { ratings ->
                    ratingsMap[product.id] = ratings
                }
            }
        }
    }



    val userProfile by profileViewModel.userProfile.collectAsState()
    LaunchedEffect(userProfile) {
        userProfile?.let {
            parentName = it.parentName

        }
    }


    val filteredProducts = if (selectedCategory == null) {
        allRecommendedProducts
    } else {
        allRecommendedProducts.filter { it.category == selectedCategory!!.name }
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Xin chào", fontSize = 14.sp, color = TextSecondary)
                        Text(
                            parentName,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        context.startActivity(intent)
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Trở về",
                            tint = PrimaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = { BottomNavigationBar(isAdmin = isAdmin) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundColor)
                .verticalScroll(rememberScrollState())
        ) {
            BannerSection()
            CategorySection(categories, selectedCategory) { clickedCategory ->
                selectedCategory = clickedCategory
            }

            PopularProductsSection(filteredProducts, context, viewModel, ratingsMap)
        }
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00BAFF))
            }
        }
    }
}

@Composable
fun BannerSection(){
    val banners = listOf(
    R.drawable.banner1,
    R.drawable.banner2,
    R.drawable.banner3,
    R.drawable.banner4,
    )
    val pagerState = rememberPagerState() // qli trang thai animation cua pager,remember ghi nho trang thai
    val scope = rememberCoroutineScope() // luong xu li, chay bat dong bo, khong block ui/ khong lam dung app
    LaunchedEffect(Unit) {// cho phep chay coroutine, unit(chi chay 1 lan roi huy coroutin)
        while (true) {
            kotlinx.coroutines.delay(3000)
            val nextPage =
                (pagerState.currentPage + 1) % banners.size // %: chia lay du, tao vong lap vo han
            pagerState.animateScrollToPage(nextPage)// cuon toi trang moi co animation
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        HorizontalPager(// vuot ngang nhieu trang
            count =banners.size,
            state =pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) { page ->
            Image(painter = painterResource(id= banners[page]),
                contentDescription = "Banner $page",
                contentScale = ContentScale.Crop,//phủ đầy khung
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .fillMaxSize()
                )
        }
        HorizontalPagerIndicator(
            pagerState = pagerState,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top=8.dp),
            activeColor = AccentColor
        )
    }
}
@Composable
fun CategorySection(
    categories : List<Category>,
    selectedCategory: Category?,
    onCategoryClick: (Category) -> Unit
){
    Column(modifier = Modifier
        .padding(vertical = 8.dp))
    {
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween ,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Danh mục", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            categories.take(4).forEach { category ->
                CategoryItemFixed(
                    category = category,
                    isSelected = category ==selectedCategory,
                    onClick ={ onCategoryClick(category)}
                )
            }
        }
    }
}

@Composable
fun CategoryItemFixed(
    category: Category,
    isSelected: Boolean =false,
    onClick: () -> Unit
){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,// can giua theo chieu ngang,
        modifier =Modifier
            .padding(horizontal = 4.dp)
            .clickable{ onClick()}
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) AccentColor else CardBackground
            ),
            modifier = Modifier.size(72.dp)
        ) {
            Image(
                painter = painterResource(id = category.iconRes),
                contentDescription = category.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            category.name,
            fontSize =12.sp,
            color = if( isSelected) AccentColor else TextPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}
@Composable
fun PopularProductsSection(
    products: List<Product>,
    context: android.content.Context,
    viewModel: KidShopViewModel,
    ratingsMap: Map<Int, List<Rating>>
){
    val allRecommendedProducts by viewModel.recommendedProducts.collectAsState()
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,// đẩy 2 item sang 2 bên
            verticalAlignment = Alignment.CenterVertically
        ){
            Text("Sản phẩm phổ biến", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(
                "Xem tất cả",
                fontSize = 12.sp,
                color = AccentColor,
                modifier = Modifier.clickable {
                    val intent = Intent(context, AllProductsActivity::class.java)
                    context.startActivity(intent)
                }
            )

        }
        Spacer(modifier = Modifier.height(8.dp))
        Column {
            products.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { product ->
                        ProductItem(
                            product = product,
                            ratings = ratingsMap[product.id] ?: emptyList(),
                            modifier = Modifier.weight(1f),
                            onClick = { clickedProduct ->//clickedProduct chinh la Product da duoc khai bao o ProductItem()
                                val intent = Intent(context, ProductDetailActivity::class.java)
                                    .apply {//lay du lieu cua san pham duoc click mang theo truyen vao ProductDetailActivity
                                        putExtra("id",clickedProduct.id)
                                        putExtra("name", clickedProduct.name)
                                        putExtra("price", clickedProduct.price)
                                        putExtra("description", clickedProduct.description)
                                        putExtra("rating", clickedProduct.rating)
                                        putExtra("imageUrl", clickedProduct.imageUrl)
                                        putExtra("category", clickedProduct.category)
                                    }
                                context.startActivity(intent)
                            }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

}
@Composable
fun ProductItem(
    product: Product,
    ratings: List<Rating>,
    modifier: Modifier = Modifier,
    onClick: (Product) -> Unit
){
    val averageRating = if (ratings.isNotEmpty()) {
        val totalRating = ratings.sumOf { it.rating }
        String.format("%.1f", totalRating.toFloat() / ratings.size)
    } else {
        "0.0"
    }
    val numberOfReviews = ratings.size

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(4.dp)
            .clickable { onClick(product) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .wrapContentHeight()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = rememberImagePainter(product.imageUrl),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Divider(
                color = Color(0xFF00BCD4),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = product.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFFFEB3B)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = averageRating,
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "($numberOfReviews đánh giá)",
                        fontSize = 10.sp,
                        color = Color(0xFFFFC107), // Màu vàng
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = "${formatCurrencyFromString(product.price)} VNĐ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFD5555)
                )
            }
        }
    }
}
@Composable
fun BottomNavigationBar(isAdmin: Boolean){
    val context = LocalContext.current

    BottomAppBar(
        containerColor = PrimaryColor,
        contentColor = Color.White,
        modifier = Modifier.height(56.dp)
    ){
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ){
            IconButton(onClick = {
                context.startActivity(Intent(context, KidShopActivity::class.java))
            }){
                Icon(Icons.Default.Home, contentDescription = "Trang chủ", modifier = Modifier.size(24.dp))
            }
            IconButton(onClick = {
                context.startActivity(Intent(context, CartActivity::class.java))
            }){
                Icon(Icons.Default.ShoppingCart, contentDescription = "Giỏ hàng", modifier = Modifier.size(24.dp))
            }


            if (isAdmin) {
                IconButton(onClick = {
                    context.startActivity(Intent(context, DashboardActivity::class.java))
                }) {
                    Icon(Icons.Default.Dashboard, contentDescription = "Dashboard", modifier = Modifier.size(24.dp))
                }
            }

            IconButton(onClick = {
                context.startActivity(Intent(context, OrderActivity::class.java))
            }) {
                Icon(Icons.Default.LocalShipping, contentDescription = "Đơn hàng", modifier = Modifier.size(24.dp))
            }
            IconButton(onClick = {
                context.startActivity(Intent(context, ProfileActivity::class.java))
            }) {
                Icon(Icons.Default.Person, contentDescription = "Cá nhân", modifier = Modifier.size(24.dp))
            }
        }
    }
}
fun formatCurrencyFromString(priceStr: String): String {
    return try {
        val number = priceStr.toLong()
        val formatter = NumberFormat.getInstance(Locale("vi", "VN"))
        formatter.format(number)
    } catch (e: NumberFormatException) {
        "0"
    }
}

